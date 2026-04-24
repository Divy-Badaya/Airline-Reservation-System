package com.airline.ui;

import com.airline.model.Flight;
import com.airline.service.FlightService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Flight search panel with source, destination, and date filters.
 * Displays results in a styled table with a "Book" action button.
 */
public class FlightSearchPanel extends JPanel {

    private final MainFrame mainFrame;
    private final FlightService flightService = new FlightService();

    // Major Indian cities for dropdowns
    private static final String[] CITIES = {
        "-- Select --", "Delhi", "Mumbai", "Bangalore", "Chennai",
        "Kolkata", "Hyderabad", "Pune", "Jaipur", "Ahmedabad", "Lucknow"
    };

    private JComboBox<String> sourceCombo;
    private JComboBox<String> destCombo;
    private JSpinner dateSpinner;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private List<Flight> currentResults;

    public FlightSearchPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("Search Flights", "Find the best flights at the best prices"), BorderLayout.NORTH);

        // ── Search Form ──
        JPanel searchPanel = UIUtils.createCardPanel();
        searchPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        // Source
        searchPanel.add(UIUtils.createStyledLabel("From:"));
        sourceCombo = UIUtils.createStyledComboBox(CITIES);
        sourceCombo.setPreferredSize(new Dimension(160, 38));
        searchPanel.add(sourceCombo);

        // Destination
        searchPanel.add(UIUtils.createStyledLabel("To:"));
        destCombo = UIUtils.createStyledComboBox(CITIES);
        destCombo.setPreferredSize(new Dimension(160, 38));
        searchPanel.add(destCombo);

        // Date
        searchPanel.add(UIUtils.createStyledLabel("Date:"));
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setPreferredSize(new Dimension(140, 38));
        dateSpinner.setFont(UIUtils.FONT_BODY);
        searchPanel.add(dateSpinner);

        // Search button
        JButton searchBtn = UIUtils.createStyledButton("Search");
        searchBtn.setPreferredSize(new Dimension(120, 38));
        searchBtn.addActionListener(e -> handleSearch());
        searchPanel.add(searchBtn);

        // Show all button
        JButton showAllBtn = UIUtils.createSecondaryButton("Show All");
        showAllBtn.setPreferredSize(new Dimension(120, 38));
        showAllBtn.addActionListener(e -> handleShowAll());
        searchPanel.add(showAllBtn);

        // ── Results Table ──
        String[] columns = {"Flight ID", "Airline", "From", "To", "Departure", "Price (₹)", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only Action column is "editable" (for button)
            }
        };

        resultsTable = new JTable(tableModel);
        UIUtils.styleTable(resultsTable);
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        resultsTable.getColumnModel().getColumn(4).setPreferredWidth(160);

        // Book button renderer in Action column
        resultsTable.getColumnModel().getColumn(6).setCellRenderer((table, value, isSelected, hasFocus, row, col) -> {
            JButton btn = new JButton("Book Now");
            btn.setFont(UIUtils.FONT_SMALL);
            btn.setBackground(UIUtils.SUCCESS);
            btn.setForeground(Color.WHITE);
            btn.setBorderPainted(false);
            return btn;
        });

        // Click handler for the Book button
        resultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = resultsTable.rowAtPoint(e.getPoint());
                int col = resultsTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 6 && currentResults != null && row < currentResults.size()) {
                    Flight selectedFlight = currentResults.get(row);
                    mainFrame.openSeatSelection(selectedFlight.getId());
                }
            }
        });

        JScrollPane scrollPane = UIUtils.createStyledScrollPane(resultsTable);

        // ── Center layout ──
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(UIUtils.BG_DARK);
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Handles the search button click with filters.
     */
    private void handleSearch() {
        String source = (String) sourceCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();

        // Clean up "-- Select --" defaults
        if ("-- Select --".equals(source)) source = null;
        if ("-- Select --".equals(dest)) dest = null;

        // Get date from spinner
        java.util.Date utilDate = (java.util.Date) dateSpinner.getValue();
        LocalDate date = utilDate.toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();

        currentResults = flightService.searchFlights(source, dest, date);
        populateTable();

        if (currentResults.isEmpty()) {
            UIUtils.showError(this, "No flights found for the selected criteria.");
        }
    }

    /**
     * Shows all flights without any filter.
     */
    private void handleShowAll() {
        currentResults = flightService.searchFlights(null, null, null);
        populateTable();
    }

    /**
     * Populates the results table with flight data.
     */
    private void populateTable() {
        tableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MMM-yyyy  HH:mm");

        for (Flight f : currentResults) {
            tableModel.addRow(new Object[]{
                f.getId(),
                f.getAirline(),
                f.getSource(),
                f.getDestination(),
                f.getDepartureTime().format(dtf),
                String.format("%.2f", f.getPrice()),
                "Book Now"
            });
        }
    }
}
