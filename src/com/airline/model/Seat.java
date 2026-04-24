package com.airline.model;


public class Seat {

    private int id;
    private int flightId;
    private String seatNumber;  // e.g., "A1", "C4", "F6"
    private boolean isBooked;

    // Default constructor
    public Seat() {}

    // Constructor for generating seats
    public Seat(int flightId, String seatNumber, boolean isBooked) {
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.isBooked = isBooked;
    }

    // Full constructor
    public Seat(int id, int flightId, String seatNumber, boolean isBooked) {
        this.id = id;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.isBooked = isBooked;
    }

    // ─── Getters & Setters ───

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }

    /**
     * Returns the row letter (A–F) from the seat number.
     */
    public char getRow() {
        return seatNumber.charAt(0);
    }

    /**
     * Returns the column number (1–6) from the seat number.
     */
    public int getColumn() {
        return Character.getNumericValue(seatNumber.charAt(1));
    }

    @Override
    public String toString() {
        return "Seat{" + seatNumber + ", flight=" + flightId +
               ", booked=" + isBooked + "}";
    }
}
