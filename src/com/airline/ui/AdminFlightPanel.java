package com.airline.ui;

import com.airline.model.Flight;
import com.airline.service.FlightService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Admin flight management panel.
 * Allows adding, editing, and deleting flights via a table + form dialog.
 */
public class AdminFlightPanel extends JPanel {

    private final MainFrame mainFrame;
    private final FlightService flightService = new FlightService();

    private DefaultTableModel tableModel;
    private JTable flightsTable;
    private List<Flight> allFlights;

    public AdminFlightPanel(MainFrame mainFrame) {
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

        JLabel title = UIUtils.createTitleLabel("Manage Flights");
        headerPanel.add(title, BorderLayout.WEST);

        // Action buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        JButton addBtn = UIUtils.createStyledButton("+ Add Flight");
        addBtn.addActionListener(e -> showFlightDialog(null));
        btnPanel.add(addBtn);

        JButton editBtn = UIUtils.createSecondaryButton("Edit Selected");
        editBtn.addActionListener(e -> handleEdit());
        btnPanel.add(editBtn);

        JButton deleteBtn = UIUtils.createDangerButton("Delete Selected");
        deleteBtn.addActionListener(e -> handleDelete());
        btnPanel.add(deleteBtn);

        headerPanel.add(btnPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ── Table ──
        String[] columns = {"ID", "Airline", "Source", "Destination", "Departure", "Price (₹)", "Seats"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        flightsTable = new JTable(tableModel);
        UIUtils.styleTable(flightsTable);
        flightsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        flightsTable.getColumnModel().getColumn(4).setPreferredWidth(160);

        add(UIUtils.createStyledScrollPane(flightsTable), BorderLayout.CENTER);
    }

    /**
     * Refreshes the flights table from the database.
     */
    public void refreshData() {
        allFlights = flightService.getAllFlights();
        tableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

        for (Flight f : allFlights) {
            tableModel.addRow(new Object[]{
                f.getId(),
                f.getAirline(),
                f.getSource(),
                f.getDestination(),
                f.getDepartureTime().format(dtf),
                String.format("%.2f", f.getPrice()),
                f.getTotalSeats()
            });
        }
    }

    /**
     * Shows the add/edit flight dialog.
     * @param flight if non-null, pre-fills the form for editing
     */
    private void showFlightDialog(Flight flight) {
        boolean isEdit = (flight != null);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIUtils.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField airlineField = UIUtils.createStyledTextField();
        JTextField sourceField = UIUtils.createStyledTextField();
        JTextField destField = UIUtils.createStyledTextField();
        JTextField timeField = UIUtils.createStyledTextField();
        JTextField priceField = UIUtils.createStyledTextField();

        timeField.setToolTipText("Format: yyyy-MM-dd HH:mm");

        if (isEdit) {
            airlineField.setText(flight.getAirline());
            sourceField.setText(flight.getSource());
            destField.setText(flight.getDestination());
            timeField.setText(flight.getDepartureTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            priceField.setText(String.format("%.2f", flight.getPrice()));
        }

        UIUtils.addFormRow(formPanel, gbc, 0, "Airline:", airlineField);
        UIUtils.addFormRow(formPanel, gbc, 1, "Source:", sourceField);
        UIUtils.addFormRow(formPanel, gbc, 2, "Destination:", destField);
        UIUtils.addFormRow(formPanel, gbc, 3, "Departure (yyyy-MM-dd HH:mm):", timeField);
        UIUtils.addFormRow(formPanel, gbc, 4, "Price (₹):", priceField);

        int result = JOptionPane.showConfirmDialog(this, formPanel,
            isEdit ? "Edit Flight" : "Add New Flight",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String airline = airlineField.getText().trim();
                String source = sourceField.getText().trim();
                String dest = destField.getText().trim();
                LocalDateTime time = LocalDateTime.parse(timeField.getText().trim(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                double price = Double.parseDouble(priceField.getText().trim());

                boolean success;
                if (isEdit) {
                    success = flightService.updateFlight(flight.getId(), airline, source, dest, time, price);
                } else {
                    success = flightService.addFlight(airline, source, dest, time, price);
                }

                if (success) {
                    UIUtils.showSuccess(this, isEdit ? "Flight updated!" : "Flight added!");
                    refreshData();
                } else {
                    UIUtils.showError(this, "Operation failed.");
                }
            } catch (DateTimeParseException e) {
                UIUtils.showError(this, "Invalid date format. Use: yyyy-MM-dd HH:mm");
            } catch (NumberFormatException e) {
                UIUtils.showError(this, "Invalid price. Enter a valid number.");
            } catch (IllegalArgumentException e) {
                UIUtils.showError(this, e.getMessage());
            }
        }
    }

    /**
     * Handles editing the selected flight.
     */
    private void handleEdit() {
        int row = flightsTable.getSelectedRow();
        if (row < 0) {
            UIUtils.showError(this, "Please select a flight to edit.");
            return;
        }
        int flightId = (int) tableModel.getValueAt(row, 0);
        Flight flight = flightService.getFlightByIdRaw(flightId);
        if (flight != null) {
            showFlightDialog(flight);
        }
    }

    /**
     * Handles deleting the selected flight.
     */
    private void handleDelete() {
        int row = flightsTable.getSelectedRow();
        if (row < 0) {
            UIUtils.showError(this, "Please select a flight to delete.");
            return;
        }
        int flightId = (int) tableModel.getValueAt(row, 0);
        String airline = (String) tableModel.getValueAt(row, 1);

        boolean confirm = UIUtils.showConfirm(this,
            "Delete flight " + airline + " (ID: " + flightId + ")?\n" +
            "This will also delete all associated seats and bookings!");

        if (confirm) {
            boolean success = flightService.deleteFlight(flightId);
            if (success) {
                UIUtils.showSuccess(this, "Flight deleted.");
                refreshData();
            } else {
                UIUtils.showError(this, "Failed to delete flight.");
            }
        }
    }
}
