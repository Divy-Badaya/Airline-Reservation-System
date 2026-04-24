package com.airline.service;

import com.airline.dao.UserDAO;
import com.airline.model.User;

import java.util.List;

/**
 * Service layer for authentication and user management.
 * Handles validation, session management, and delegates to UserDAO.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    // Current logged-in user (acts as a simple session)
    private static User currentUser;

    /**
     * Attempts to log in with the given credentials.
     * @return User object if login successful, null otherwise
     */
    public User login(String email, String password) {
        // Validate input
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        User user = userDAO.login(email.trim(), password);
        if (user != null) {
            currentUser = user;
        }
        return user;
    }

    /**
     * Registers a new user after validation.
     * @return true if registration was successful
     */
    public boolean register(String name, String email, String password, String confirmPassword) {
        // Validate name
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        // Validate email format
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        // Validate password length
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        // Validate password match
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = new User(name.trim(), email.trim(), password, "USER");
        return userDAO.register(user);
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Returns the currently logged-in user.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Checks if a user is currently logged in.
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Checks if the current user is an admin.
     */
    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /**
     * Returns all registered users (for admin panel).
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * Returns total user count.
     */
    public int getUserCount() {
        return userDAO.getUserCount();
    }
}
