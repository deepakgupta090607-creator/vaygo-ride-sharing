package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.Admin;
import com.vaygo.model.Driver;
import com.vaygo.model.Passenger;
import com.vaygo.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * User Data Access Object (DAO) for MySQL operations.
 */
public class UserDAO {

    public User mapResultSetToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String passwordHash = rs.getString("password_hash");
        String role = rs.getString("role");
        String college = rs.getString("college_name");
        String studentId = rs.getString("student_id");
        boolean isVerified = rs.getBoolean("is_verified");
        double trustScore = rs.getDouble("trust_score");
        int ridesCompleted = rs.getInt("total_rides_completed");

        User user;
        if ("DRIVER".equalsIgnoreCase(role)) {
            user = new Driver(id, name, email, phone, passwordHash, college, studentId, isVerified, trustScore, ridesCompleted);
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            user = new Admin(id, name, email, phone, passwordHash, college, studentId, isVerified, trustScore, ridesCompleted);
        } else {
            user = new Passenger(id, name, email, phone, passwordHash, college, studentId, isVerified, trustScore, ridesCompleted);
        }
        try { user.setGender(rs.getString("gender")); } catch (SQLException ignored) {}
        try { user.setEmergencyContact(rs.getString("emergency_contact")); } catch (SQLException ignored) {}
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }

    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password_hash = ?";
        return DBConnection.queryOne(sql, this::mapResultSetToUser, email.trim().toLowerCase(), password);
    }

    public User getById(int userId) throws SQLException {
        return DBConnection.queryOne("SELECT * FROM users WHERE user_id = ?", this::mapResultSetToUser, userId);
    }

    public User getByEmail(String email) throws SQLException {
        return DBConnection.queryOne("SELECT * FROM users WHERE email = ?", this::mapResultSetToUser, email.trim().toLowerCase());
    }

    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, phone, password_hash, role, college_name, student_id, is_verified, trust_score, total_rides_completed, gender, emergency_contact) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                user.getName(),
                user.getEmail().toLowerCase(),
                user.getPhone(),
                user.getPasswordHash(),
                user.getRole(),
                user.getCollegeName(),
                user.getStudentId(),
                user.isVerified(),
                user.getTrustScore(),
                user.getTotalRidesCompleted(),
                user.getGender(),
                user.getEmergencyContact()
        );
        if (genId > 0) user.setUserId(genId);
        return genId;
    }

    public boolean updateUserRole(int userId, String role) throws SQLException {
        return DBConnection.executeUpdate("UPDATE users SET role = ? WHERE user_id = ?", role.toUpperCase(), userId) > 0;
    }

    public boolean deleteUser(int userId) throws SQLException {
        return DBConnection.executeUpdate("DELETE FROM users WHERE user_id = ?", userId) > 0;
    }

    public boolean setVerificationStatus(int userId, boolean verified) throws SQLException {
        return DBConnection.executeUpdate("UPDATE users SET is_verified = ? WHERE user_id = ?", verified, userId) > 0;
    }

    public boolean updateTrustScore(int userId, double newScore) throws SQLException {
        return DBConnection.executeUpdate("UPDATE users SET trust_score = ? WHERE user_id = ?", newScore, userId) > 0;
    }

    public List<User> getAllUsers() throws SQLException {
        return DBConnection.queryList("SELECT * FROM users ORDER BY user_id ASC", this::mapResultSetToUser);
    }
}
