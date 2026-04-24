package com.airline.ui;

import com.airline.model.Flight;
import com.airline.model.Seat;
import com.airline.service.FlightService;
import com.airline.service.SeatService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Seat selection panel with a visual 6×6 grid layout.
 * Displays seats color-coded: green=available, red=booked, blue=selected.
 * Includes an aisle gap between columns 3 and 4.
 */
public class SeatSelectionPanel extends JPanel {

    private final MainFrame mainFrame;
    private final SeatService seatService = new SeatService();
    private final FlightService flightService = new FlightService();

    private int currentFlightId;
    private String selectedSeat = null;
    private JButton selectedButton = null;

    private JPanel seatGrid;
    private JLabel flightInfoLabel;
    private JLabel selectedSeatLabel;
    private JLabel priceLabel;
    private JButton proceedBtn;
    private double currentPrice;

    // Map seat number → button for quick access
    private final Map<String, JButton> seatButtons = new HashMap<>();

    public SeatSelectionPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("Select Your Seat", "Choose your preferred seat"), BorderLayout.NORTH);

        // ── Center: Flight info + Seat Grid ──
        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(UIUtils.BG_DARK);

        // Flight info bar
        JPanel infoBar = UIUtils.createCardPanel();
        infoBar.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));
        flightInfoLabel = UIUtils.createStyledLabel("Flight: ---");
        flightInfoLabel.setFont(UIUtils.FONT_HEADING);
        infoBar.add(flightInfoLabel);
        centerPanel.add(infoBar, BorderLayout.NORTH);

        // Seat grid panel
        JPanel gridWrapper = new JPanel(new GridBagLayout());
        gridWrapper.setBackground(UIUtils.BG_DARK);

        seatGrid = new JPanel();
        seatGrid.setBackground(UIUtils.BG_CARD);
        seatGrid.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.BORDER, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        gridWrapper.add(seatGrid);
        centerPanel.add(gridWrapper, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ── Bottom: Legend + Selection info + Proceed ──
        JPanel bottomPanel = UIUtils.createCardPanel();
        bottomPanel.setLayout(new BorderLayout(10, 5));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        legend.setOpaque(false);
        addLegendItem(legend, UIUtils.SEAT_AVAILABLE, "Available");
        addLegendItem(legend, UIUtils.SEAT_BOOKED, "Booked");
        addLegendItem(legend, UIUtils.SEAT_SELECTED, "Selected");
        bottomPanel.add(legend, BorderLayout.WEST);

        // Selection info
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        selectionPanel.setOpaque(false);
        selectedSeatLabel = UIUtils.createStyledLabel("Selected: None");
        selectedSeatLabel.setFont(UIUtils.FONT_HEADING);
        priceLabel = UIUtils.createStyledLabel("Price: ₹0.00");
        priceLabel.setFont(UIUtils.FONT_HEADING);
        priceLabel.setForeground(UIUtils.SUCCESS);
        selectionPanel.add(selectedSeatLabel);
        selectionPanel.add(priceLabel);
        bottomPanel.add(selectionPanel, BorderLayout.CENTER);

        // Proceed button
        proceedBtn = UIUtils.createStyledButton("Proceed to Payment →");
        proceedBtn.setEnabled(false);
        proceedBtn.addActionListener(e -> handleProceed());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(proceedBtn);
        bottomPanel.add(btnPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Loads and displays seats for the given flight.
     */
    public void loadSeats(int flightId) {
        this.currentFlightId = flightId;
        this.selectedSeat = null;
        this.selectedButton = null;
        seatButtons.clear();

        // Get flight info
        Flight flight = flightService.getFlightById(flightId);
        if (flight == null) {
            UIUtils.showError(this, "Flight not found.");
            return;
        }
        currentPrice = flight.getPrice();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        flightInfoLabel.setText(String.format("%s  |  %s → %s  |  %s  |  ₹%.2f",
            flight.getAirline(), flight.getSource(), flight.getDestination(),
            flight.getDepartureTime().format(dtf), flight.getPrice()));

        // Build seat grid
        seatGrid.removeAll();
        List<Seat> seats = seatService.getSeatsByFlightId(flightId);

        // Create a lookup map
        Map<String, Boolean> seatMap = new HashMap<>();
        for (Seat seat : seats) {
            seatMap.put(seat.getSeatNumber(), seat.isBooked());
        }

        // Grid layout: 6 rows x 7 cols (extra col for aisle gap)
        seatGrid.setLayout(new GridLayout(7, 8, 5, 5)); // +1 row for column headers

        // Column headers
        seatGrid.add(new JLabel("")); // Empty corner
        for (int col = 1; col <= 6; col++) {
            JLabel colLabel = new JLabel(String.valueOf(col), SwingConstants.CENTER);
            colLabel.setFont(UIUtils.FONT_HEADING);
            colLabel.setForeground(UIUtils.TEXT_SECONDARY);
            if (col == 4) {
                // Add aisle gap label before col 4
                JLabel aisleLabel = new JLabel("", SwingConstants.CENTER);
                seatGrid.add(aisleLabel);
            }
            seatGrid.add(colLabel);
        }

        // Seat rows
        for (char row : SeatService.ROWS) {
            // Row label
            JLabel rowLabel = new JLabel(String.valueOf(row), SwingConstants.CENTER);
            rowLabel.setFont(UIUtils.FONT_HEADING);
            rowLabel.setForeground(UIUtils.TEXT_SECONDARY);
            seatGrid.add(rowLabel);

            for (int col = 1; col <= 6; col++) {
                if (col == 4) {
                    // Aisle gap
                    seatGrid.add(new JLabel(""));
                }

                String seatNum = "" + row + col;
                Boolean booked = seatMap.getOrDefault(seatNum, false);

                JButton seatBtn = new JButton(seatNum);
                seatBtn.setFont(UIUtils.FONT_SMALL);
                seatBtn.setForeground(Color.WHITE);
                seatBtn.setFocusPainted(false);
                seatBtn.setBorderPainted(false);
                seatBtn.setPreferredSize(new Dimension(55, 40));
                seatBtn.setOpaque(true);

                if (booked) {
                    seatBtn.setBackground(UIUtils.SEAT_BOOKED);
                    seatBtn.setEnabled(false);
                    seatBtn.setToolTipText("Seat " + seatNum + " — Booked");
                } else {
                    seatBtn.setBackground(UIUtils.SEAT_AVAILABLE);
                    seatBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    seatBtn.setToolTipText("Seat " + seatNum + " — Available");
                    seatBtn.addActionListener(e -> selectSeat(seatNum, seatBtn));
                }

                seatButtons.put(seatNum, seatBtn);
                seatGrid.add(seatBtn);
            }
        }

        // Update bottom labels
        selectedSeatLabel.setText("Selected: None");
        priceLabel.setText("Price: ₹" + String.format("%.2f", currentPrice));
        proceedBtn.setEnabled(false);

        seatGrid.revalidate();
        seatGrid.repaint();
    }

    /**
     * Handles seat selection — deselects previous, highlights new.
     */
    private void selectSeat(String seatNumber, JButton button) {
        // Deselect previous
        if (selectedButton != null) {
            selectedButton.setBackground(UIUtils.SEAT_AVAILABLE);
        }

        // Select new
        selectedSeat = seatNumber;
        selectedButton = button;
        button.setBackground(UIUtils.SEAT_SELECTED);

        selectedSeatLabel.setText("Selected: " + seatNumber);
        proceedBtn.setEnabled(true);
    }

    /**
     * Handles the Proceed to Payment button.
     */
    private void handleProceed() {
        if (selectedSeat == null) {
            UIUtils.showError(this, "Please select a seat first.");
            return;
        }
        mainFrame.openPayment(currentFlightId, selectedSeat, currentPrice);
    }

    /**
     * Adds a colored legend item to the panel.
     */
    private void addLegendItem(JPanel panel, Color color, String text) {
        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(18, 18));
        panel.add(colorBox);

        JLabel label = UIUtils.createStyledLabel(text);
        label.setFont(UIUtils.FONT_SMALL);
        panel.add(label);
    }
}
