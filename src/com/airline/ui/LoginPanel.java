package com.airline.ui;

import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.util.UIUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Login screen panel with email and password fields.
 * Redirects to User Dashboard or Admin Dashboard based on role.
 */
public class LoginPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AuthService authService = new AuthService();

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new GridBagLayout());
        initComponents();
    }

    private void initComponents() {
        // Center card
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(420, 440));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ── Title ──
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel title = UIUtils.createTitleLabel("✈ SkyBook");
        card.add(title, gbc);

        gbc.gridy = 1;
        JLabel subtitle = new JLabel("Sign in to your account", SwingConstants.CENTER);
        subtitle.setFont(UIUtils.FONT_BODY);
        subtitle.setForeground(UIUtils.TEXT_SECONDARY);
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;

        // ── Email ──
        gbc.gridy = 2;
        UIUtils.addFormRow(card, gbc, 2, "Email:", emailField = UIUtils.createStyledTextField());

        // ── Password ──
        UIUtils.addFormRow(card, gbc, 3, "Password:", passwordField = UIUtils.createStyledPasswordField());

        // ── Login Button ──
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 10, 8, 10);

        JButton loginBtn = UIUtils.createStyledButton("Login");
        loginBtn.setPreferredSize(new Dimension(200, 42));
        loginBtn.addActionListener(e -> handleLogin());
        card.add(loginBtn, gbc);

        // ── Register Link ──
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 10, 8, 10);
        JButton registerLink = new JButton("Don't have an account? Register here");
        registerLink.setFont(UIUtils.FONT_SMALL);
        registerLink.setForeground(UIUtils.ACCENT_BLUE);
        registerLink.setBackground(UIUtils.BG_CARD);
        registerLink.setBorderPainted(false);
        registerLink.setFocusPainted(false);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addActionListener(e -> mainFrame.navigateTo(MainFrame.REGISTER));
        card.add(registerLink, gbc);

        // Add card to center
        add(card);
    }

    /**
     * Handles the login button click.
     */
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(email, password);
            if (user != null) {
                // Clear fields
                emailField.setText("");
                passwordField.setText("");

                // Navigate based on role
                if (user.isAdmin()) {
                    mainFrame.navigateTo(MainFrame.ADMIN_DASH);
                } else {
                    mainFrame.navigateTo(MainFrame.FLIGHT_SEARCH);
                }
                UIUtils.showSuccess(this, "Welcome back, " + user.getName() + "!");
            } else {
                UIUtils.showError(this, "Invalid email or password.");
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            UIUtils.showError(this, "Connection error:\n" + ex.getMessage());
        }
    }
}
