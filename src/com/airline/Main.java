package com.airline;

import com.airline.ui.MainFrame;
import com.airline.util.DBConnection;

import javax.swing.*;

/**
 * Entry point for the SkyBook Airline Reservation System.
 * Initializes the database connection and launches the main Swing UI.
 */
public class Main {

    public static void main(String[] args) {
        // Set dark look & feel (FlatLaf or system default)
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            // Override default colors for dialogs
            UIManager.put("OptionPane.background", new java.awt.Color(0x1A, 0x1A, 0x2E));
            UIManager.put("Panel.background", new java.awt.Color(0x1A, 0x1A, 0x2E));
            UIManager.put("OptionPane.messageForeground", new java.awt.Color(0xEA, 0xEA, 0xEA));
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }

        // Test database connection on startup
        try {
            DBConnection.getConnection();
            System.out.println("[Main] Database connection verified.");
        } catch (Exception e) {
            System.err.println("[Main] WARNING - Database connection failed: " + e.getMessage());
            System.err.println("[Main] The application will launch but database operations will fail.");
            System.err.println("[Main] Please ensure MySQL is running and the schema is loaded.");
        }

        // Launch the Swing UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
