package com.vaygo.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * Manages database configuration loading from db.properties or system environments.
 */
public class DBConfig {
    private static volatile String url = "jdbc:mysql://localhost:3306/vaygo_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&createDatabaseIfNotExist=true";
    private static volatile String user = "root";
    private static volatile String password = "root";
    private static volatile String driver = "com.mysql.cj.jdbc.Driver";

    static {
        loadProperties();
    }

    public static synchronized void loadProperties() {
        Properties props = new Properties();
        // Try multiple locations for db.properties
        File[] candidateFiles = new File[] {
                new File("resources/db.properties"),
                new File("db.properties"),
                new File("../resources/db.properties")
        };

        boolean loaded = false;
        for (File f : candidateFiles) {
            if (f.exists()) {
                try (InputStream in = new FileInputStream(f)) {
                    props.load(in);
                    loaded = true;
                    break;
                } catch (Exception ignored) {}
            }
        }

        if (!loaded) {
            // Try classpath
            try (InputStream in = DBConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                    loaded = true;
                }
            } catch (Exception ignored) {}
        }

        if (loaded) {
            if (props.getProperty("db.url") != null) url = props.getProperty("db.url");
            if (props.getProperty("db.user") != null) user = props.getProperty("db.user");
            if (props.getProperty("db.password") != null) password = props.getProperty("db.password");
            if (props.getProperty("db.driver") != null) driver = props.getProperty("db.driver");
        }
    }

    public static synchronized String getUrl() {
        return url;
    }

    public static synchronized void setUrl(String newUrl) {
        url = newUrl;
    }

    public static synchronized String getUser() {
        return user;
    }

    public static synchronized void setUser(String newUser) {
        user = newUser;
    }

    public static synchronized String getPassword() {
        return password;
    }

    public static synchronized void setPassword(String newPassword) {
        password = newPassword;
    }

    public static synchronized String getDriver() {
        return driver;
    }
}
