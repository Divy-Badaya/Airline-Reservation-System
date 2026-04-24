package com.airline.model;

import java.time.LocalDateTime;


public class Booking {

    private int id;
    private String bookingCode;     // Unique code like "BK-XXXXXX"
    private int userId;
    private int flightId;
    private String seatNumber;
    private LocalDateTime bookingDate;
    private String status;          // "CONFIRMED" or "CANCELLED"
    private String paymentMethod;   // "CARD" or "UPI"
    private double amountPaid;

    // Transient fields for display (not stored in bookings table, joined from other tables)
    private String userName;
    private String airline;
    private String source;
    private String destination;
    private LocalDateTime departureTime;

    // Default constructor
    public Booking() {}

    // Constructor for creating a new booking
    public Booking(String bookingCode, int userId, int flightId, String seatNumber,
                   String paymentMethod, double amountPaid) {
        this.bookingCode = bookingCode;
        this.userId = userId;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.status = "CONFIRMED";
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    // ─── Transient Getters & Setters (for joined data) ──────────────────────

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public boolean isConfirmed() { return "CONFIRMED".equalsIgnoreCase(status); }

    @Override
    public String toString() {
        return "Booking{code='" + bookingCode + "', flight=" + flightId +
               ", seat='" + seatNumber + "', status='" + status + "'}";
    }
}
