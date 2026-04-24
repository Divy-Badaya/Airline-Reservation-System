package com.airline.ui;

import com.airline.model.Booking;
import com.airline.service.BookingService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Admin bookings panel with all bookings table and date/email filters.
 */
public class AdminBookingsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final BookingService bookingService = new BookingService();

    private DefaultTableModel tableModel;
    private JTable bookingsTable;
    private JTextField dateFilterField;
    private JTextField emailFilterField;

    public AdminBookingsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("All Bookings", "View and filter all system bookings"), BorderLayout.NORTH);

        // ── Filter Bar ──
        JPanel filterPanel = UIUtils.createCardPanel();
        filterPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

        filterPanel.add(UIUtils.createStyledLabel("Date (yyyy-MM-dd):"));
        dateFilterField = UIUtils.createStyledTextField();
        dateFilterField.setPreferredSize(new Dimension(150, 38));
        filterPanel.add(dateFilterField);

        filterPanel.add(UIUtils.createStyledLabel("User Email:"));
        emailFilterField = UIUtils.createStyledTextField();
        emailFilterField.setPreferredSize(new Dimension(200, 38));
        filterPanel.add(emailFilterField);

        JButton filterBtn = UIUtils.createStyledButton("Filter");
        filterBtn.setPreferredSize(new Dimension(100, 38));
        filterBtn.addActionListener(e -> handleFilter());
        filterPanel.add(filterBtn);

        JButton resetBtn = UIUtils.createSecondaryButton("Show All");
        resetBtn.setPreferredSize(new Dimension(100, 38));
        resetBtn.addActionListener(e -> refreshData());
        filterPanel.add(resetBtn);

        // ── Table ──
        String[] columns = {"ID", "Code", "User", "Airline", "Route", "Departure", "Seat", "Amount", "Payment", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        bookingsTable = new JTable(tableModel);
        UIUtils.styleTable(bookingsTable);
        bookingsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        bookingsTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        bookingsTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        bookingsTable.getColumnModel().getColumn(5).setPreferredWidth(140);

        // ── Layout ──
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBackground(UIUtils.BG_DARK);
        contentPanel.add(filterPanel, BorderLayout.NORTH);
        contentPanel.add(UIUtils.createStyledScrollPane(bookingsTable), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Refreshes the table with all bookings.
     */
    public void refreshData() {
        dateFilterField.setText("");
        emailFilterField.setText("");
        populateTable(bookingService.getAllBookings());
    }

    /**
     * Handles the filter button click.
     */
    private void handleFilter() {
        LocalDate date = null;
        String dateText = dateFilterField.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                date = LocalDate.parse(dateText, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                UIUtils.showError(this, "Invalid date format. Use: yyyy-MM-dd");
                return;
            }
        }

        String email = emailFilterField.getText().trim();
        if (email.isEmpty()) email = null;

        List<Booking> results = bookingService.filterBookings(date, email);
        populateTable(results);

        if (results.isEmpty()) {
            UIUtils.showError(this, "No bookings found for the given filters.");
        }
    }

    /**
     * Populates the table with a list of bookings.
     */
    private void populateTable(List<Booking> bookings) {
        tableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

        for (Booking b : bookings) {
            tableModel.addRow(new Object[]{
                b.getId(),
                b.getBookingCode(),
                b.getUserName() != null ? b.getUserName() : "—",
                b.getAirline() != null ? b.getAirline() : "—",
                (b.getSource() != null ? b.getSource() : "") + " → " +
                    (b.getDestination() != null ? b.getDestination() : ""),
                b.getDepartureTime() != null ? b.getDepartureTime().format(dtf) : "—",
                b.getSeatNumber(),
                "₹" + String.format("%.2f", b.getAmountPaid()),
                b.getPaymentMethod(),
                b.getStatus()
            });
        }
    }
}
