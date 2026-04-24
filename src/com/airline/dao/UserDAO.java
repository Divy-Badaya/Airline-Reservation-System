package com.airline.dao;

import com.airline.model.User;
import com.airline.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User entity.
 * We only close PreparedStatements and ResultSets via try-with-resources.
 */
public class UserDAO {

    /**
     * Registers a new user in the database.
     * @return true if registration was successful, false if email already exists
     * @throws RuntimeException if a database error occurs
     */
    public boolean register(User user) {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getName());
                stmt.setString(2, user.getEmail());
                stmt.setString(3, user.getPassword());
                stmt.setString(4, user.getRole() != null ? user.getRole() : "USER");

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    ResultSet keys = stmt.getGeneratedKeys();
                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // Duplicate email — return false so the UI shows "email already exists"
            System.err.println("[UserDAO] Email already exists: " + user.getEmail());
            return false;
        } catch (SQLException e) {
            System.err.println("[UserDAO] Registration error: " + e.getMessage());
            throw new RuntimeException("Database error during registration: " + e.getMessage(), e);
        }
        return false;
    }

    /**
     * Authenticates a user by email and password.
     * @return User object if credentials are valid, null otherwise
     * @throws RuntimeException if a database error occurs
     */
    public User login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email);
                stmt.setString(2, password);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return extractUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Login error: " + e.getMessage());
            throw new RuntimeException("Database error during login: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Retrieves all registered users (for admin panel).
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    users.add(extractUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Error fetching users: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Fetches a user by their ID.
     */
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return extractUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Error fetching user by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns the total count of registered users.
     */
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Error counting users: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Helper method to extract a User from a ResultSet row.
     */
    private User extractUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("role")
        );
    }
}
