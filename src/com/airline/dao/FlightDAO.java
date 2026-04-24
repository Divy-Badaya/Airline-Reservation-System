package com.airline.dao;

import com.airline.model.Flight;
import com.airline.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Flight entity.
 * Auto-generates seats when a new flight is added.
 */
public class FlightDAO {

    private final SeatDAO seatDAO = new SeatDAO();

    /**
     * Adds a new flight and auto-generates 36 seats (A1–F6).
     */
    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (airline, source, destination, departure_time, price, total_seats) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, flight.getAirline());
                stmt.setString(2, flight.getSource());
                stmt.setString(3, flight.getDestination());
                stmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
                stmt.setDouble(5, flight.getPrice());
                stmt.setInt(6, flight.getTotalSeats() > 0 ? flight.getTotalSeats() : 36);

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    ResultSet keys = stmt.getGeneratedKeys();
                    if (keys.next()) {
                        int flightId = keys.getInt(1);
                        flight.setId(flightId);
                        seatDAO.generateSeatsForFlight(flightId);
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error adding flight: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return false;
    }

    /**
     * Updates an existing flight's details.
     */
    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET airline=?, source=?, destination=?, departure_time=?, price=? WHERE id=?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, flight.getAirline());
                stmt.setString(2, flight.getSource());
                stmt.setString(3, flight.getDestination());
                stmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
                stmt.setDouble(5, flight.getPrice());
                stmt.setInt(6, flight.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error updating flight: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a flight by ID. Seats are cascade-deleted by the database.
     */
    public boolean deleteFlight(int flightId) {
        String deleteBookings = "DELETE FROM bookings WHERE flight_id = ?";
        String deleteFlight = "DELETE FROM flights WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(deleteBookings)) {
                stmt.setInt(1, flightId);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement(deleteFlight)) {
                stmt.setInt(1, flightId);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error deleting flight: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    /**
     * Searches flights by source, destination, and date.
     */
    public List<Flight> searchFlights(String source, String destination, LocalDate date) {
        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM flights WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (source != null && !source.isEmpty()) {
            sql.append(" AND LOWER(source) = LOWER(?)");
            params.add(source);
        }
        if (destination != null && !destination.isEmpty()) {
            sql.append(" AND LOWER(destination) = LOWER(?)");
            params.add(destination);
        }
        if (date != null) {
            sql.append(" AND DATE(departure_time) = ?");
            params.add(Date.valueOf(date));
        }
        sql.append(" ORDER BY departure_time");

        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    stmt.setObject(i + 1, params.get(i));
                }
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    flights.add(extractFlight(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error searching flights: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return flights;
    }

    /**
     * Returns all flights in the database.
     */
    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_time";
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    flights.add(extractFlight(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error fetching all flights: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return flights;
    }

    /**
     * Fetches a single flight by its ID.
     */
    public Flight getFlightById(int id) {
        String sql = "SELECT * FROM flights WHERE id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return extractFlight(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error fetching flight: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns total number of flights.
     */
    public int getFlightCount() {
        String sql = "SELECT COUNT(*) FROM flights";
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[FlightDAO] Error counting flights: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Helper: extracts a Flight object from a ResultSet row.
     */
    private Flight extractFlight(ResultSet rs) throws SQLException {
        return new Flight(
            rs.getInt("id"),
            rs.getString("airline"),
            rs.getString("source"),
            rs.getString("destination"),
            rs.getTimestamp("departure_time").toLocalDateTime(),
            rs.getDouble("price"),
            rs.getInt("total_seats")
        );
    }
}
