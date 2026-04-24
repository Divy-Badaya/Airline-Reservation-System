package com.airline.ui;

import com.airline.model.Booking;
import com.airline.model.Flight;
import com.airline.service.AuthService;
import com.airline.service.BookingService;
import com.airline.service.FlightService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Payment simulation panel with card/UPI input and dummy validation.
 * On successful payment, creates the booking and navigates to the ticket screen.
 */
public class PaymentPanel extends JPanel {

    private final MainFrame mainFrame;
    private final BookingService bookingService = new BookingService();
    private final FlightService flightService = new FlightService();

    private int flightId;
    private String seatNumber;
    private double price;

    // UI components
    private JLabel summaryLabel;
    private JRadioButton cardRadio;
    private JRadioButton upiRadio;
    private JPanel cardPanel;
    private JPanel upiPanel;
    private JTextField cardNumberField;
    private JTextField cardNameField;
    private JTextField cardExpiryField;
    private JTextField cardCvvField;
    private JTextField upiIdField;

    public PaymentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("Payment", "Complete your booking"), BorderLayout.NORTH);

        // ── Center ──
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UIUtils.BG_DARK);

        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(500, 480));

        // Booking summary
        summaryLabel = new JLabel("", SwingConstants.CENTER);
        summaryLabel.setFont(UIUtils.FONT_BODY);
        summaryLabel.setForeground(UIUtils.TEXT_PRIMARY);
        summaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(summaryLabel);
        card.add(Box.createVerticalStrut(15));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(UIUtils.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(15));

        // Payment method radio buttons
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        radioPanel.setOpaque(false);
        cardRadio = new JRadioButton("Credit/Debit Card");
        upiRadio = new JRadioButton("UPI");
        cardRadio.setFont(UIUtils.FONT_BODY);
        upiRadio.setFont(UIUtils.FONT_BODY);
        cardRadio.setForeground(UIUtils.TEXT_PRIMARY);
        upiRadio.setForeground(UIUtils.TEXT_PRIMARY);
        cardRadio.setOpaque(false);
        upiRadio.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(cardRadio);
        bg.add(upiRadio);
        cardRadio.setSelected(true);
        radioPanel.add(cardRadio);
        radioPanel.add(upiRadio);
        radioPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(radioPanel);
        card.add(Box.createVerticalStrut(15));

        // Card input panel
        cardPanel = createCardInputPanel();
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(cardPanel);

        // UPI input panel
        upiPanel = createUpiInputPanel();
        upiPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        upiPanel.setVisible(false);
        card.add(upiPanel);

        // Toggle payment method panels
        cardRadio.addActionListener(e -> { cardPanel.setVisible(true); upiPanel.setVisible(false); });
        upiRadio.addActionListener(e -> { cardPanel.setVisible(false); upiPanel.setVisible(true); });

        card.add(Box.createVerticalStrut(20));

        // Pay button
        JButton payBtn = UIUtils.createStyledButton("Pay Now  →");
        payBtn.setPreferredSize(new Dimension(220, 45));
        payBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        payBtn.addActionListener(e -> handlePayment());
        card.add(payBtn);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Sets booking details from the seat selection screen.
     */
    public void setBookingDetails(int flightId, String seatNumber, double price) {
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.price = price;

        // Update summary
        Flight flight = flightService.getFlightById(flightId);
        if (flight != null) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
            summaryLabel.setText(String.format(
                "<html><center>%s | %s → %s<br>%s | Seat: <b>%s</b><br><br>" +
                "<span style='font-size:18px; color:#06D6A0;'>Amount: ₹%.2f</span></center></html>",
                flight.getAirline(), flight.getSource(), flight.getDestination(),
                flight.getDepartureTime().format(dtf), seatNumber, price
            ));
        }

        // Clear input fields
        cardNumberField.setText("");
        cardNameField.setText("");
        cardExpiryField.setText("");
        cardCvvField.setText("");
        upiIdField.setText("");
    }

    /**
     * Creates the credit/debit card input panel.
     */
    private JPanel createCardInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cardNumberField = UIUtils.createStyledTextField();
        cardNameField = UIUtils.createStyledTextField();
        cardExpiryField = UIUtils.createStyledTextField();
        cardCvvField = UIUtils.createStyledTextField();

        cardNumberField.setPreferredSize(new Dimension(300, 38));
        UIUtils.addFormRow(panel, gbc, 0, "Card Number:", cardNumberField);
        UIUtils.addFormRow(panel, gbc, 1, "Name on Card:", cardNameField);
        UIUtils.addFormRow(panel, gbc, 2, "Expiry (MM/YY):", cardExpiryField);
        UIUtils.addFormRow(panel, gbc, 3, "CVV:", cardCvvField);

        return panel;
    }

    /**
     * Creates the UPI input panel.
     */
    private JPanel createUpiInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        upiIdField = UIUtils.createStyledTextField();
        upiIdField.setPreferredSize(new Dimension(300, 38));
        UIUtils.addFormRow(panel, gbc, 0, "UPI ID:", upiIdField);

        return panel;
    }

    /**
     * Handles payment validation and booking creation.
     */
    private void handlePayment() {
        String paymentMethod;

        // Validate payment inputs
        if (cardRadio.isSelected()) {
            paymentMethod = "CARD";
            String cardNum = cardNumberField.getText().replaceAll("\\s", "");
            String name = cardNameField.getText().trim();
            String expiry = cardExpiryField.getText().trim();
            String cvv = cardCvvField.getText().trim();

            if (cardNum.length() != 16 || !cardNum.matches("\\d+")) {
                UIUtils.showError(this, "Please enter a valid 16-digit card number.");
                return;
            }
            if (name.isEmpty()) {
                UIUtils.showError(this, "Please enter the name on your card.");
                return;
            }
            if (!expiry.matches("\\d{2}/\\d{2}")) {
                UIUtils.showError(this, "Please enter expiry in MM/YY format.");
                return;
            }
            if (cvv.length() != 3 || !cvv.matches("\\d+")) {
                UIUtils.showError(this, "Please enter a valid 3-digit CVV.");
                return;
            }
        } else {
            paymentMethod = "UPI";
            String upiId = upiIdField.getText().trim();
            if (!upiId.matches("[\\w.]+@[\\w]+")) {
                UIUtils.showError(this, "Please enter a valid UPI ID (e.g., name@upi).");
                return;
            }
        }

        // Create booking
        try {
            int userId = AuthService.getCurrentUser().getId();
            Booking booking = bookingService.createBooking(userId, flightId, seatNumber, paymentMethod, price);

            if (booking != null) {
                UIUtils.showSuccess(this, "🎉 Payment successful! Booking confirmed.\nBooking Code: " + booking.getBookingCode());
                mainFrame.showTicket(booking.getId());
            } else {
                UIUtils.showError(this, "Booking failed. Please try again.");
            }
        } catch (RuntimeException ex) {
            UIUtils.showError(this, ex.getMessage());
        }
    }
}
