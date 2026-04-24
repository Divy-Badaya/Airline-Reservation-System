package com.airline.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton utility class for managing MySQL JDBC connections.
 * Provides a centralized database connection to be reused across the application.
 *
 * IMPORTANT: The returned connection should NOT be closed by callers.
 * It is a long-lived singleton managed by this class.
 */
public class DBConnection {

    // Database configuration
    private static final String URL = "jdbc:mysql://localhost:3306/airline_reservation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String USER = "root";
    private static final String PASSWORD = "java@123";

    private static Connection connection;
    private static String lastError = null;

    // Private constructor to prevent instantiation
    private DBConnection() {}

    /**
     * Returns a singleton database connection. Creates a new one if it doesn't exist
     * or if the existing one is closed.
     *
     * Callers should NOT close this connection — it is shared across the app.
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC driver explicitly
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                lastError = null;
                System.out.println("[DB] Connection established successfully.");
            }
        } catch (ClassNotFoundException e) {
            lastError = "MySQL JDBC Driver not found. Ensure mysql-connector-j JAR is in the classpath.";
            throw new SQLException(lastError, e);
        } catch (SQLException e) {
            lastError = "Database connection failed: " + e.getMessage();
            throw e;
        }
        return connection;
    }

    /**
     * Returns the last connection error message, or null if no error.
     */
    public static String getLastError() {
        return lastError;
    }

    /**
     * Closes the database connection if it is open.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
