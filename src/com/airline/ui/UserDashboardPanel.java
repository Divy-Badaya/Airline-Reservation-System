package com.airline.ui;

import com.airline.model.Booking;
import com.airline.service.AuthService;
import com.airline.service.BookingService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * User dashboard showing upcoming bookings and booking history.
 * Allows booking cancellation from this screen.
 */
public class UserDashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final BookingService bookingService = new BookingService();

    private JLabel welcomeLabel;
    private DefaultTableModel upcomingModel;
    private DefaultTableModel historyModel;
    private JTable upcomingTable;
    private JTable historyTable;
    private List<Booking> upcomingBookings;
    private List<Booking> allBookings;

    public UserDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIUtils.BG_DARK);
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        welcomeLabel = new JLabel("Welcome!");
        welcomeLabel.setFont(UIUtils.FONT_TITLE);
        welcomeLabel.setForeground(UIUtils.ACCENT);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton searchBtn = UIUtils.createStyledButton("Book a Flight");
        searchBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.FLIGHT_SEARCH));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(searchBtn);
        headerPanel.add(btnPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // ── Content: Two tables stacked ──
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        contentPanel.setBackground(UIUtils.BG_DARK);

        // Upcoming Bookings
        JPanel upcomingPanel = createTableSection("✈ Upcoming Bookings", true);
        contentPanel.add(upcomingPanel);

        // Booking History
        JPanel historyPanel = createTableSection("📋 Booking History", false);
        contentPanel.add(historyPanel);

        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Creates a table section with title and optional cancel button.
     */
    private JPanel createTableSection(String title, boolean isUpcoming) {
        JPanel panel = UIUtils.createCardPanel();
        panel.setLayout(new BorderLayout(0, 8));

        // Section header
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIUtils.FONT_SUBTITLE);
        titleLabel.setForeground(UIUtils.TEXT_PRIMARY);
        headerRow.add(titleLabel, BorderLayout.WEST);

        if (isUpcoming) {
            JButton cancelBtn = UIUtils.createDangerButton("Cancel Selected");
            cancelBtn.setPreferredSize(new Dimension(160, 35));
            cancelBtn.addActionListener(e -> handleCancel());
            headerRow.add(cancelBtn, BorderLayout.EAST);
        }
        panel.add(headerRow, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Code", "Airline", "Route", "Departure", "Seat", "Amount", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);

        if (isUpcoming) {
            upcomingModel = model;
            upcomingTable = table;
        } else {
            historyModel = model;
            historyTable = table;
        }

        panel.add(UIUtils.createStyledScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Refreshes booking data for the current user.
     */
    public void refreshData() {
        if (!AuthService.isLoggedIn()) return;

        welcomeLabel.setText("Welcome, " + AuthService.getCurrentUser().getName() + "!");

        allBookings = bookingService.getUserBookings(AuthService.getCurrentUser().getId());

        // Split into upcoming (confirmed) and history (all)
        upcomingBookings = allBookings.stream()
            .filter(Booking::isConfirmed)
            .collect(Collectors.toList());

        populateTable(upcomingModel, upcomingBookings);
        populateTable(historyModel, allBookings);
    }

    /**
     * Populates a table model with booking data.
     */
    private void populateTable(DefaultTableModel model, List<Booking> bookings) {
        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

        for (Booking b : bookings) {
            model.addRow(new Object[]{
                b.getId(),
                b.getBookingCode(),
                b.getAirline() != null ? b.getAirline() : "—",
                (b.getSource() != null ? b.getSource() : "") + " → " +
                    (b.getDestination() != null ? b.getDestination() : ""),
                b.getDepartureTime() != null ? b.getDepartureTime().format(dtf) : "—",
                b.getSeatNumber(),
                "₹" + String.format("%.2f", b.getAmountPaid()),
                b.getStatus()
            });
        }
    }

    /**
     * Handles booking cancellation.
     */
    private void handleCancel() {
        int selectedRow = upcomingTable.getSelectedRow();
        if (selectedRow < 0) {
            UIUtils.showError(this, "Please select a booking to cancel.");
            return;
        }

        int bookingId = (int) upcomingModel.getValueAt(selectedRow, 0);
        String bookingCode = (String) upcomingModel.getValueAt(selectedRow, 1);

        boolean confirm = UIUtils.showConfirm(this,
            "Are you sure you want to cancel booking " + bookingCode + "?\nThis action cannot be undone.");

        if (confirm) {
            try {
                boolean cancelled = bookingService.cancelBooking(bookingId);
                if (cancelled) {
                    UIUtils.showSuccess(this, "Booking " + bookingCode + " has been cancelled.\nYour seat has been freed.");
                    refreshData();
                } else {
                    UIUtils.showError(this, "Failed to cancel booking.");
                }
            } catch (Exception ex) {
                UIUtils.showError(this, ex.getMessage());
            }
        }
    }
}
