package com.airline.service;

import com.airline.dao.FlightDAO;
import com.airline.dao.SeatDAO;
import com.airline.model.Flight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for flight operations.
 * Implements dynamic pricing and delegates CRUD to FlightDAO.
 */
public class FlightService {

    private final FlightDAO flightDAO = new FlightDAO();
    private final SeatDAO seatDAO = new SeatDAO();

    // Dynamic pricing threshold: price increases when occupancy exceeds this %
    private static final double HIGH_DEMAND_THRESHOLD = 0.70; // 70%
    private static final double PRICE_INCREASE_FACTOR = 1.10; // 10% increase

    /**
     * Searches for flights with optional filters.
     * Applies dynamic pricing if seats are filling up.
     */
    public List<Flight> searchFlights(String source, String destination, LocalDate date) {
        List<Flight> flights = flightDAO.searchFlights(source, destination, date);
        // Apply dynamic pricing to each flight
        for (Flight flight : flights) {
            applyDynamicPricing(flight);
        }
        return flights;
    }

    /**
     * Gets all flights (for admin panel). No dynamic pricing applied.
     */
    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }

    /**
     * Gets a flight by ID with dynamic pricing applied.
     */
    public Flight getFlightById(int id) {
        Flight flight = flightDAO.getFlightById(id);
        if (flight != null) {
            applyDynamicPricing(flight);
        }
        return flight;
    }

    /**
     * Gets a flight by ID without dynamic pricing (for admin editing).
     */
    public Flight getFlightByIdRaw(int id) {
        return flightDAO.getFlightById(id);
    }

    /**
     * Adds a new flight (admin only).
     */
    public boolean addFlight(String airline, String source, String destination,
                             LocalDateTime departureTime, double price) {
        if (airline == null || airline.trim().isEmpty()) {
            throw new IllegalArgumentException("Airline name is required.");
        }
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source city is required.");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination city is required.");
        }
        if (source.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("Source and destination cannot be the same.");
        }
        if (departureTime == null || departureTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Departure time must be in the future.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }

        Flight flight = new Flight(airline.trim(), source.trim(), destination.trim(),
                                   departureTime, price, 36);
        return flightDAO.addFlight(flight);
    }

    /**
     * Updates an existing flight (admin only).
     */
    public boolean updateFlight(int id, String airline, String source, String destination,
                                LocalDateTime departureTime, double price) {
        if (airline == null || airline.trim().isEmpty()) {
            throw new IllegalArgumentException("Airline name is required.");
        }
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source city is required.");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination city is required.");
        }

        Flight flight = new Flight(id, airline.trim(), source.trim(), destination.trim(),
                                   departureTime, price, 36);
        return flightDAO.updateFlight(flight);
    }

    /**
     * Deletes a flight (admin only).
     */
    public boolean deleteFlight(int flightId) {
        return flightDAO.deleteFlight(flightId);
    }

    /**
     * Returns total flight count.
     */
    public int getFlightCount() {
        return flightDAO.getFlightCount();
    }

    /**
     * Applies dynamic pricing: increases price by 10% if more than 70% seats are booked.
     * This modifies the flight's price in-memory only (does NOT update the DB).
     */
    private void applyDynamicPricing(Flight flight) {
        int bookedSeats = seatDAO.getBookedSeatCount(flight.getId());
        int totalSeats = flight.getTotalSeats();

        if (totalSeats > 0) {
            double occupancy = (double) bookedSeats / totalSeats;
            if (occupancy >= HIGH_DEMAND_THRESHOLD) {
                double adjustedPrice = flight.getPrice() * PRICE_INCREASE_FACTOR;
                flight.setPrice(Math.round(adjustedPrice * 100.0) / 100.0);
            }
        }
    }
}
