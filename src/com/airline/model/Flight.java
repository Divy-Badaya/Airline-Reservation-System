package com.airline.model;

import java.time.LocalDateTime;

    
public class Flight {

    private int id;
    private String airline;
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private double price;
    private int totalSeats;

    // Default constructor
    public Flight() {}

    // Constructor for adding a new flight (no id)
    public Flight(String airline, String source, String destination,
                  LocalDateTime departureTime, double price, int totalSeats) {
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.price = price;
        this.totalSeats = totalSeats;
    }

    // Full constructor
    public Flight(int id, String airline, String source, String destination,
                  LocalDateTime departureTime, double price, int totalSeats) {
        this.id = id;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.price = price;
        this.totalSeats = totalSeats;
    }

    // ─── Getters & Setters ───

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    @Override
    public String toString() {
        return "Flight{id=" + id + ", airline='" + airline + "', " +
               source + " → " + destination + ", " + departureTime + ", ₹" + price + "}";
    }
}
