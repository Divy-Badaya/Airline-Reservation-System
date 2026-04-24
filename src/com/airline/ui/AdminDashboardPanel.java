package com.airline.ui;

import com.airline.service.BookingService;
import com.airline.service.FlightService;
import com.airline.service.AuthService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Admin dashboard showing system statistics and quick navigation to admin sub-panels.
 */
public class AdminDashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final FlightService flightService = new FlightService();
    private final BookingService bookingService = new BookingService();
    private final AuthService authService = new AuthService();

    private JLabel flightCountLabel;
    private JLabel bookingCountLabel;
    private JLabel userCountLabel;

    public AdminDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(10, 30, 30, 30));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("Admin Dashboard", "Manage flights, bookings, and users"), BorderLayout.NORTH);

        // ── Center: Stats Cards + Nav Cards ──
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(UIUtils.BG_DARK);

        // ── Stats Row ──
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        flightCountLabel = createStatCard(statsPanel, "✈ Total Flights", "0", UIUtils.ACCENT_BLUE);
        bookingCountLabel = createStatCard(statsPanel, "📋 Active Bookings", "0", UIUtils.SUCCESS);
        userCountLabel = createStatCard(statsPanel, "👤 Registered Users", "0", UIUtils.WARNING);

        centerPanel.add(statsPanel);
        centerPanel.add(Box.createVerticalStrut(30));

        // ── Navigation Cards ──
        JPanel navPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        navPanel.setOpaque(false);
        navPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        navPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        createNavCard(navPanel, "✈ Manage Flights",
            "Add, edit, delete flights", UIUtils.ACCENT_BLUE, MainFrame.ADMIN_FLIGHTS);
        createNavCard(navPanel, "📋 View Bookings",
            "All bookings with filters", UIUtils.SUCCESS, MainFrame.ADMIN_BOOKINGS);
        createNavCard(navPanel, "👤 View Users",
            "All registered users", UIUtils.WARNING, MainFrame.ADMIN_USERS);

        centerPanel.add(navPanel);

        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Creates a stat card showing a count with color accent.
     * @return the value JLabel so it can be updated later
     */
    private JLabel createStatCard(JPanel parent, String title, String value, Color accentColor) {
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIUtils.FONT_BODY);
        titleLabel.setForeground(UIUtils.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(8));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLabel);

        parent.add(card);
        return valueLabel;
    }

    /**
     * Creates a clickable navigation card.
     */
    private void createNavCard(JPanel parent, String title, String subtitle, Color accentColor, String target) {
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIUtils.FONT_SUBTITLE);
        titleLabel.setForeground(accentColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(8));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(UIUtils.FONT_BODY);
        subLabel.setForeground(UIUtils.TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subLabel);

        card.add(Box.createVerticalStrut(15));

        JButton goBtn = UIUtils.createStyledButton("Open →");
        goBtn.setBackground(accentColor);
        goBtn.setPreferredSize(new Dimension(120, 35));
        goBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        goBtn.addActionListener(e -> mainFrame.navigateTo(target));
        card.add(goBtn);

        parent.add(card);
    }

    /**
     * Refreshes statistics from the database.
     */
    public void refreshData() {
        flightCountLabel.setText(String.valueOf(flightService.getFlightCount()));
        bookingCountLabel.setText(String.valueOf(bookingService.getBookingCount()));
        userCountLabel.setText(String.valueOf(authService.getUserCount()));
    }
}
