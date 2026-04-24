package com.airline.ui;

import com.airline.model.Booking;
import com.airline.service.BookingService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Ticket display panel styled like an airline boarding pass.
 * Shows booking details and allows saving as PDF or text file.
 */
public class TicketPanel extends JPanel {

    private final MainFrame mainFrame;
    private final BookingService bookingService = new BookingService();

    private Booking currentBooking;
    private JPanel ticketCard;
    private JLabel codeLabel, nameLabel, flightLabel, routeLabel;
    private JLabel dateLabel, seatLabel, amountLabel, statusLabel, paymentLabel;

    public TicketPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("🎫 Your Boarding Pass", "Booking confirmed!"), BorderLayout.NORTH);

        // ── Ticket Card ──
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UIUtils.BG_DARK);

        ticketCard = new JPanel();
        ticketCard.setBackground(new Color(0x1C, 0x2D, 0x55));
        ticketCard.setLayout(new BoxLayout(ticketCard, BoxLayout.Y_AXIS));
        ticketCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.ACCENT, 2),
            new EmptyBorder(25, 30, 25, 30)
        ));
        ticketCard.setPreferredSize(new Dimension(520, 380));

        // Airline header
        JLabel airlineHeader = new JLabel("✈ SkyBook Airlines", SwingConstants.CENTER);
        airlineHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        airlineHeader.setForeground(UIUtils.ACCENT);
        airlineHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        ticketCard.add(airlineHeader);
        ticketCard.add(Box.createVerticalStrut(5));

        // Booking code
        codeLabel = new JLabel("", SwingConstants.CENTER);
        codeLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        codeLabel.setForeground(UIUtils.SUCCESS);
        codeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ticketCard.add(codeLabel);
        ticketCard.add(Box.createVerticalStrut(10));

        // Divider
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(UIUtils.BORDER);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        ticketCard.add(sep1);
        ticketCard.add(Box.createVerticalStrut(10));

        // Details grid
        JPanel detailsGrid = new JPanel(new GridLayout(0, 2, 10, 8));
        detailsGrid.setOpaque(false);

        nameLabel = addDetailRow(detailsGrid, "Passenger");
        flightLabel = addDetailRow(detailsGrid, "Airline");
        routeLabel = addDetailRow(detailsGrid, "Route");
        dateLabel = addDetailRow(detailsGrid, "Departure");
        seatLabel = addDetailRow(detailsGrid, "Seat");
        amountLabel = addDetailRow(detailsGrid, "Amount Paid");
        paymentLabel = addDetailRow(detailsGrid, "Payment");
        statusLabel = addDetailRow(detailsGrid, "Status");

        detailsGrid.setAlignmentX(Component.CENTER_ALIGNMENT);
        ticketCard.add(detailsGrid);

        ticketCard.add(Box.createVerticalStrut(10));
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(UIUtils.BORDER);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        ticketCard.add(sep2);

        centerWrapper.add(ticketCard);
        add(centerWrapper, BorderLayout.CENTER);

        // ── Bottom: Action buttons ──
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(UIUtils.BG_DARK);

        JButton savePdfBtn = UIUtils.createStyledButton("Save as PDF");
        savePdfBtn.addActionListener(e -> saveAsPdf());
        bottomPanel.add(savePdfBtn);

        JButton saveTxtBtn = UIUtils.createSecondaryButton("Save as Text");
        saveTxtBtn.addActionListener(e -> saveAsText());
        bottomPanel.add(saveTxtBtn);

        JButton dashBtn = UIUtils.createSecondaryButton("My Bookings");
        dashBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.USER_DASH));
        bottomPanel.add(dashBtn);

        JButton searchBtn = UIUtils.createSecondaryButton("Search More Flights");
        searchBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.FLIGHT_SEARCH));
        bottomPanel.add(searchBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Loads and displays a booking on the ticket card.
     */
    public void loadBooking(int bookingId) {
        currentBooking = bookingService.getBookingById(bookingId);
        if (currentBooking == null) {
            UIUtils.showError(this, "Booking not found.");
            return;
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

        codeLabel.setText(currentBooking.getBookingCode());
        nameLabel.setText(currentBooking.getUserName() != null ? currentBooking.getUserName() : "—");
        flightLabel.setText(currentBooking.getAirline() != null ? currentBooking.getAirline() : "—");
        routeLabel.setText(currentBooking.getSource() + " → " + currentBooking.getDestination());
        dateLabel.setText(currentBooking.getDepartureTime() != null ?
            currentBooking.getDepartureTime().format(dtf) : "—");
        seatLabel.setText(currentBooking.getSeatNumber());
        amountLabel.setText("₹" + String.format("%.2f", currentBooking.getAmountPaid()));
        paymentLabel.setText(currentBooking.getPaymentMethod());
        statusLabel.setText(currentBooking.getStatus());
        statusLabel.setForeground(currentBooking.isConfirmed() ? UIUtils.SUCCESS : UIUtils.DANGER);
    }

    /**
     * Adds a labeled detail row to the grid.
     * @return the value JLabel for later updates
     */
    private JLabel addDetailRow(JPanel panel, String label) {
        JLabel keyLabel = new JLabel(label + ":");
        keyLabel.setFont(UIUtils.FONT_BODY);
        keyLabel.setForeground(UIUtils.TEXT_SECONDARY);
        panel.add(keyLabel);

        JLabel valueLabel = new JLabel("—");
        valueLabel.setFont(UIUtils.FONT_HEADING);
        valueLabel.setForeground(UIUtils.TEXT_PRIMARY);
        panel.add(valueLabel);

        return valueLabel;
    }

    /**
     * Saves the ticket as a PDF file using OpenPDF.
     */
    private void saveAsPdf() {
        if (currentBooking == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Ticket_" + currentBooking.getBookingCode() + ".pdf"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try {
            File file = chooser.getSelectedFile();
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            // Title
            com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new Color(0xE9, 0x45, 0x60));
            Paragraph title = new Paragraph("SkyBook Airlines — Boarding Pass", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            doc.add(new Paragraph(" "));

            // Booking code
            com.lowagie.text.Font codeFont = FontFactory.getFont(FontFactory.COURIER_BOLD, 18, new Color(0x06, 0xD6, 0xA0));
            Paragraph code = new Paragraph("Booking Code: " + currentBooking.getBookingCode(), codeFont);
            code.setAlignment(Element.ALIGN_CENTER);
            doc.add(code);

            doc.add(new Paragraph(" "));

            // Details table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(80);
            table.setSpacingBefore(10);

            com.lowagie.text.Font labelFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            com.lowagie.text.Font valueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            addPdfRow(table, "Passenger", currentBooking.getUserName(), labelFont, valueFont);
            addPdfRow(table, "Airline", currentBooking.getAirline(), labelFont, valueFont);
            addPdfRow(table, "Route", currentBooking.getSource() + " → " + currentBooking.getDestination(), labelFont, valueFont);

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
            addPdfRow(table, "Departure", currentBooking.getDepartureTime() != null ?
                currentBooking.getDepartureTime().format(dtf) : "—", labelFont, valueFont);
            addPdfRow(table, "Seat", currentBooking.getSeatNumber(), labelFont, valueFont);
            addPdfRow(table, "Amount", "Rs. " + String.format("%.2f", currentBooking.getAmountPaid()), labelFont, valueFont);
            addPdfRow(table, "Payment", currentBooking.getPaymentMethod(), labelFont, valueFont);
            addPdfRow(table, "Status", currentBooking.getStatus(), labelFont, valueFont);

            doc.add(table);
            doc.close();

            UIUtils.showSuccess(this, "Ticket saved as PDF: " + file.getAbsolutePath());
        } catch (Exception e) {
            UIUtils.showError(this, "Failed to save PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Adds a row to the PDF table.
     */
    private void addPdfRow(PdfPTable table, String label, String value,
                           com.lowagie.text.Font labelFont, com.lowagie.text.Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorderWidth(0.5f);
        labelCell.setPadding(6);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "—", valueFont));
        valueCell.setBorderWidth(0.5f);
        valueCell.setPadding(6);
        table.addCell(valueCell);
    }

    /**
     * Saves the ticket as a plain text file.
     */
    private void saveAsText() {
        if (currentBooking == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Ticket_" + currentBooking.getBookingCode() + ".txt"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        String ticketText =
            "═══════════════════════════════════════════\n" +
            "         ✈ SkyBook Airlines \n" +
            "              BOARDING PASS\n" +
            "═══════════════════════════════════════════\n" +
            "  Booking Code : " + currentBooking.getBookingCode() + "\n" +
            "  Passenger    : " + currentBooking.getUserName() + "\n" +
            "  Airline      : " + currentBooking.getAirline() + "\n" +
            "  Route        : " + currentBooking.getSource() + " → " + currentBooking.getDestination() + "\n" +
            "  Departure    : " + (currentBooking.getDepartureTime() != null ?
                currentBooking.getDepartureTime().format(dtf) : "—") + "\n" +
            "  Seat         : " + currentBooking.getSeatNumber() + "\n" +
            "  Amount       : ₹" + String.format("%.2f", currentBooking.getAmountPaid()) + "\n" +
            "  Payment      : " + currentBooking.getPaymentMethod() + "\n" +
            "  Status       : " + currentBooking.getStatus() + "\n" +
            "═══════════════════════════════════════════\n" +
            "  Thank you for flying with SkyBook!\n" +
            "═══════════════════════════════════════════\n";

        try {
            java.io.FileWriter writer = new java.io.FileWriter(chooser.getSelectedFile());
            writer.write(ticketText);
            writer.close();
            UIUtils.showSuccess(this, "Ticket saved: " + chooser.getSelectedFile().getAbsolutePath());
        } catch (Exception e) {
            UIUtils.showError(this, "Failed to save ticket: " + e.getMessage());
        }
    }
}
