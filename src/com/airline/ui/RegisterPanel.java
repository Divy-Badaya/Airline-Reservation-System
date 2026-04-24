package com.airline.ui;

import com.airline.service.AuthService;
import com.airline.util.UIUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Registration screen panel with name, email, password, and confirm password fields.
 */
public class RegisterPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AuthService authService = new AuthService();

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new GridBagLayout());
        initComponents();
    }

    private void initComponents() {
        // Center card
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(450, 520));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ── Title ──
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel title = UIUtils.createTitleLabel("Create Account");
        card.add(title, gbc);

        gbc.gridy = 1;
        JLabel subtitle = new JLabel("Join SkyBook today", SwingConstants.CENTER);
        subtitle.setFont(UIUtils.FONT_BODY);
        subtitle.setForeground(UIUtils.TEXT_SECONDARY);
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;

        // ── Name ──
        nameField = UIUtils.createStyledTextField();
        UIUtils.addFormRow(card, gbc, 2, "Full Name:", nameField);

        // ── Email ──
        emailField = UIUtils.createStyledTextField();
        UIUtils.addFormRow(card, gbc, 3, "Email:", emailField);

        // ── Password ──
        passwordField = UIUtils.createStyledPasswordField();
        UIUtils.addFormRow(card, gbc, 4, "Password:", passwordField);

        // ── Confirm Password ──
        confirmPasswordField = UIUtils.createStyledPasswordField();
        UIUtils.addFormRow(card, gbc, 5, "Confirm:", confirmPasswordField);

        // ── Register Button ──
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 10, 8, 10);

        JButton registerBtn = UIUtils.createStyledButton("Register");
        registerBtn.setPreferredSize(new Dimension(200, 42));
        registerBtn.addActionListener(e -> handleRegister());
        card.add(registerBtn, gbc);

        // ── Login Link ──
        gbc.gridy = 7;
        gbc.insets = new Insets(5, 10, 8, 10);
        JButton loginLink = new JButton("Already have an account? Login here");
        loginLink.setFont(UIUtils.FONT_SMALL);
        loginLink.setForeground(UIUtils.ACCENT_BLUE);
        loginLink.setBackground(UIUtils.BG_CARD);
        loginLink.setBorderPainted(false);
        loginLink.setFocusPainted(false);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addActionListener(e -> mainFrame.navigateTo(MainFrame.LOGIN));
        card.add(loginLink, gbc);

        add(card);
    }

    /**
     * Handles the registration button click.
     */
    private void handleRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        try {
            boolean success = authService.register(name, email, password, confirmPassword);
            if (success) {
                // Clear fields
                nameField.setText("");
                emailField.setText("");
                passwordField.setText("");
                confirmPasswordField.setText("");

                UIUtils.showSuccess(this, "Registration successful! Please login.");
                mainFrame.navigateTo(MainFrame.LOGIN);
            } else {
                UIUtils.showError(this, "An account with this email already exists.");
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            UIUtils.showError(this, "Connection error:\n" + ex.getMessage());
        }
    }
}
