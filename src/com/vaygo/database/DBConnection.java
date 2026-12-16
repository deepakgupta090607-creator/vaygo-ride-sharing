package com.vaygo.database;

import com.vaygo.config.DBConfig;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple, reliable JDBC Database Manager for VAYGO.
 * Provides connection management, clean query/update helpers, and ACID transaction support.
 */
public class DBConnection {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    public interface TransactionTask<T> {
        T run(Connection conn) throws SQLException;
    }

    static {
        try {
            Class.forName(DBConfig.getDriver());
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private DBConnection() {}

    /**
     * Opens and returns a fresh JDBC Connection using db.properties.
     */
    public static Connection getConnection() throws SQLException {
        DBConfig.loadProperties();
        return DriverManager.getConnection(
                DBConfig.getUrl(),
                DBConfig.getUser(),
                DBConfig.getPassword()
        );
    }

    /**
     * Tests whether MySQL is reachable with current credentials.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ─── Clean Query & Update Helpers (eliminates DAO boilerplate) ───────────

    public static <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        List<T> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = prepare(conn, sql, false, params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
        }
        return list;
    }

    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = prepare(conn, sql, false, params);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapper.map(rs);
            }
        }
        return null;
    }

    public static int executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = prepare(conn, sql, false, params)) {
            return ps.executeUpdate();
        }
    }

    public static int executeInsert(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = prepare(conn, sql, true, params)) {
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Runs a database task inside an ACID transaction (auto-commits on success, rolls back on error).
     */
    public static <T> T runInTransaction(TransactionTask<T> task) throws SQLException {
        Connection conn = getConnection();
        try {
            conn.setAutoCommit(false);
            T result = task.run(conn);
            conn.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {}
        }
    }

    private static PreparedStatement prepare(Connection conn, String sql, boolean returnKeys, Object... params) throws SQLException {
        PreparedStatement ps = returnKeys
                ? conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                : conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    // ─── Auto Schema Initialization ──────────────────────────────────────────

    /**
     * Checks if VAYGO tables exist; if not, runs database/vaygo.sql automatically.
     */
    public static void initializeDatabaseIfRequired() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'users'")) {
            if (!rs.next()) {
                System.out.println("VAYGO tables not found. Running database/vaygo.sql...");
                executeSqlScript(new File("database/vaygo.sql"));
                System.out.println("VAYGO schema and sample data loaded!");
            } else {
                try (ResultSet colRs = stmt.executeQuery("SHOW COLUMNS FROM users LIKE 'name'")) {
                    if (!colRs.next()) {
                        System.out.println("Outdated users schema detected. Re-initializing from database/vaygo.sql...");
                        executeSqlScript(new File("database/vaygo.sql"));
                        System.out.println("VAYGO schema and sample data loaded!");
                        return;
                    }
                }
                ensureSafetySchemaColumns(stmt);
            }
        } catch (Exception e) {
            System.err.println("DB initialization notice: " + e.getMessage());
        }
    }

    /**
     * Safely upgrades an existing database with Women Safety & SOS columns/tables.
     */
    private static void ensureSafetySchemaColumns(Statement stmt) {
        String[] upgrades = {
            "ALTER TABLE users ADD COLUMN gender VARCHAR(20) DEFAULT 'OTHER'",
            "ALTER TABLE users ADD COLUMN emergency_contact VARCHAR(20) DEFAULT '1091'",
            "ALTER TABLE rides ADD COLUMN women_only BOOLEAN DEFAULT FALSE",
            "CREATE TABLE IF NOT EXISTS sos_alerts ("
                    + "alert_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "ride_id INT, "
                    + "location_text VARCHAR(200) NOT NULL, "
                    + "status ENUM('ACTIVE', 'ACKNOWLEDGED', 'RESOLVED') DEFAULT 'ACTIVE', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_sos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)"
        };
        for (String sql : upgrades) {
            try {
                stmt.execute(sql);
            } catch (SQLException ignored) {
                // Column/table already exists
            }
        }
    }

    /**
     * Executes an SQL script file (supports DELIMITER blocks for procedures/triggers).
     */
    public static void executeSqlScript(File scriptFile) {
        if (!scriptFile.exists()) {
            System.err.println("SQL script not found: " + scriptFile.getAbsolutePath());
            return;
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             BufferedReader reader = new BufferedReader(new FileReader(scriptFile))) {

            StringBuilder sql = new StringBuilder();
            String delimiter = ";";
            String line;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("//")) {
                    continue;
                }
                if (trimmed.toUpperCase().startsWith("DELIMITER ")) {
                    delimiter = trimmed.substring(10).trim();
                    continue;
                }
                sql.append(line).append('\n');

                if (trimmed.endsWith(delimiter)) {
                    String query = sql.toString().trim();
                    if (query.endsWith(delimiter)) {
                        query = query.substring(0, query.length() - delimiter.length()).trim();
                    }
                    if (!query.isEmpty()) {
                        try {
                            stmt.execute(query);
                        } catch (SQLException ex) {
                            if (!ex.getMessage().contains("already exists") && !ex.getMessage().contains("DROP TABLE")) {
                                System.err.println("SQL Notice: " + ex.getMessage());
                            }
                        }
                    }
                    sql.setLength(0);
                }
            }
        } catch (Exception e) {
            System.err.println("Error executing SQL script: " + e.getMessage());
        }
    }
}
