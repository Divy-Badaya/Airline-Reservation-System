package com.airline.ui;

import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.util.UIUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Main application frame using CardLayout for screen navigation.
 * This is the top-level container that manages all panels/screens.
 */
public class MainFrame extends JFrame {

    // Panel name constants for CardLayout navigation
    public static final String LOGIN        = "LOGIN";
    public static final String REGISTER     = "REGISTER";
    public static final String FLIGHT_SEARCH= "FLIGHT_SEARCH";
    public static final String SEAT_SELECT  = "SEAT_SELECT";
    public static final String PAYMENT      = "PAYMENT";
    public static final String TICKET       = "TICKET";
    public static final String USER_DASH    = "USER_DASHBOARD";
    public static final String ADMIN_DASH   = "ADMIN_DASHBOARD";
    public static final String ADMIN_FLIGHTS= "ADMIN_FLIGHTS";
    public static final String ADMIN_BOOKINGS="ADMIN_BOOKINGS";
    public static final String ADMIN_USERS  = "ADMIN_USERS";

    private final CardLayout cardLayout;
    private final JPanel mainPanel;      // Content area with CardLayout
    private final JPanel navPanel;       // Top navigation bar

    // Service
    private final AuthService authService = new AuthService();

    // Screen references (needed for data refresh)
    private FlightSearchPanel flightSearchPanel;
    private SeatSelectionPanel seatSelectionPanel;
    private PaymentPanel paymentPanel;
    private TicketPanel ticketPanel;
    private UserDashboardPanel userDashboardPanel;
    private AdminDashboardPanel adminDashboardPanel;
    private AdminFlightPanel adminFlightPanel;
    private AdminBookingsPanel adminBookingsPanel;
    private AdminUsersPanel adminUsersPanel;

    public MainFrame() {
        setTitle("✈ SkyBook — Airline Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null); // Center on screen

        // Set dark look and feel
        getContentPane().setBackground(UIUtils.BG_DARK);

        // Navigation bar
        navPanel = createNavBar();

        // Main content area with card layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(UIUtils.BG_DARK);

        // Initialize all screens
        initScreens();

        // Layout: nav at top, content below
        setLayout(new BorderLayout());
        add(navPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        // Start at login screen
        navigateTo(LOGIN);
        updateNavBar();
    }

    /**
     * Initializes all screen panels and adds them to the CardLayout.
     */
    private void initScreens() {
        // Auth screens
        mainPanel.add(new LoginPanel(this), LOGIN);
        mainPanel.add(new RegisterPanel(this), REGISTER);

        // User screens
        flightSearchPanel = new FlightSearchPanel(this);
        seatSelectionPanel = new SeatSelectionPanel(this);
        paymentPanel = new PaymentPanel(this);
        ticketPanel = new TicketPanel(this);
        userDashboardPanel = new UserDashboardPanel(this);

        mainPanel.add(flightSearchPanel, FLIGHT_SEARCH);
        mainPanel.add(seatSelectionPanel, SEAT_SELECT);
        mainPanel.add(paymentPanel, PAYMENT);
        mainPanel.add(ticketPanel, TICKET);
        mainPanel.add(userDashboardPanel, USER_DASH);

        // Admin screens
        adminDashboardPanel = new AdminDashboardPanel(this);
        adminFlightPanel = new AdminFlightPanel(this);
        adminBookingsPanel = new AdminBookingsPanel(this);
        adminUsersPanel = new AdminUsersPanel(this);

        mainPanel.add(adminDashboardPanel, ADMIN_DASH);
        mainPanel.add(adminFlightPanel, ADMIN_FLIGHTS);
        mainPanel.add(adminBookingsPanel, ADMIN_BOOKINGS);
        mainPanel.add(adminUsersPanel, ADMIN_USERS);
    }

    /**
     * Navigates to the specified panel and refreshes it if needed.
     */
    public void navigateTo(String panelName) {
        cardLayout.show(mainPanel, panelName);
        updateNavBar();

        // Refresh data on certain panels when navigating to them
        switch (panelName) {
            case USER_DASH:
                userDashboardPanel.refreshData();
                break;
            case ADMIN_DASH:
                adminDashboardPanel.refreshData();
                break;
            case ADMIN_FLIGHTS:
                adminFlightPanel.refreshData();
                break;
            case ADMIN_BOOKINGS:
                adminBookingsPanel.refreshData();
                break;
            case ADMIN_USERS:
                adminUsersPanel.refreshData();
                break;
        }
    }

    /**
     * Sets up the seat selection panel for a specific flight.
     */
    public void openSeatSelection(int flightId) {
        seatSelectionPanel.loadSeats(flightId);
        navigateTo(SEAT_SELECT);
    }

    /**
     * Sets up the payment panel with booking details.
     */
    public void openPayment(int flightId, String seatNumber, double price) {
        paymentPanel.setBookingDetails(flightId, seatNumber, price);
        navigateTo(PAYMENT);
    }

    /**
     * Shows the ticket screen with booking details.
     */
    public void showTicket(int bookingId) {
        ticketPanel.loadBooking(bookingId);
        navigateTo(TICKET);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  Navigation Bar
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Creates the top navigation bar.
     */
    private JPanel createNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UIUtils.BG_MEDIUM);
        nav.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UIUtils.ACCENT));
        nav.setPreferredSize(new Dimension(0, 50));

        // Logo / Brand
        JLabel brand = new JLabel("  ✈ SkyBook");
        brand.setFont(UIUtils.FONT_SUBTITLE);
        brand.setForeground(UIUtils.ACCENT);
        nav.add(brand, BorderLayout.WEST);

        return nav;
    }

    /**
     * Updates the navigation bar based on the current user's role.
     */
    private void updateNavBar() {
        // Remove old button panel if it exists
        BorderLayout layout = (BorderLayout) navPanel.getLayout();
        Component eastComp = layout.getLayoutComponent(BorderLayout.EAST);
        if (eastComp != null) {
            navPanel.remove(eastComp);
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 8));
        buttonPanel.setOpaque(false);

        if (AuthService.isLoggedIn()) {
            User user = AuthService.getCurrentUser();

            if (user.isAdmin()) {
                // Admin navigation
                addNavButton(buttonPanel, "Dashboard", ADMIN_DASH);
                addNavButton(buttonPanel, "Flights", ADMIN_FLIGHTS);
                addNavButton(buttonPanel, "Bookings", ADMIN_BOOKINGS);
                addNavButton(buttonPanel, "Users", ADMIN_USERS);
            } else {
                // User navigation
                addNavButton(buttonPanel, "Search Flights", FLIGHT_SEARCH);
                addNavButton(buttonPanel, "My Bookings", USER_DASH);
            }

            // User name label
            JLabel userLabel = new JLabel(user.getName() + "  ");
            userLabel.setFont(UIUtils.FONT_SMALL);
            userLabel.setForeground(UIUtils.TEXT_SECONDARY);
            buttonPanel.add(userLabel);

            // Logout button
            JButton logoutBtn = new JButton("Logout");
            logoutBtn.setFont(UIUtils.FONT_SMALL);
            logoutBtn.setForeground(UIUtils.DANGER);
            logoutBtn.setBackground(UIUtils.BG_MEDIUM);
            logoutBtn.setBorderPainted(false);
            logoutBtn.setFocusPainted(false);
            logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            logoutBtn.addActionListener(e -> {
                authService.logout();
                navigateTo(LOGIN);
            });
            buttonPanel.add(logoutBtn);
        }

        navPanel.add(buttonPanel, BorderLayout.EAST);
        navPanel.revalidate();
        navPanel.repaint();
    }

    /**
     * Adds a navigation button to the given panel.
     */
    private void addNavButton(JPanel panel, String text, String target) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_SMALL);
        btn.setForeground(UIUtils.TEXT_PRIMARY);
        btn.setBackground(UIUtils.BG_LIGHT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> navigateTo(target));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(UIUtils.ACCENT);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(UIUtils.BG_LIGHT);
            }
        });

        panel.add(btn);
    }
}
