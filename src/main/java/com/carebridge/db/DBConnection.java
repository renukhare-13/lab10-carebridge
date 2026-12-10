package com.carebridge.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections to the MySQL database running in Docker.
 * Settings can be overridden with environment variables if needed.
 */
public final class DBConnection {

    private static final String URL = env("CAREBRIDGE_DB_URL",
            "jdbc:mysql://localhost:3307/carebridge_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = env("CAREBRIDGE_DB_USER", "carebridge");
    private static final String PASSWORD = env("CAREBRIDGE_DB_PASSWORD", "carebridge123");

    private DBConnection() {
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Returns true when the database can be reached. Used at startup. */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(3);
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
