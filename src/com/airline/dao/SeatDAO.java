package com.airline.dao;

import com.airline.model.Seat;
import com.airline.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Seat entity.
 * Handles seat generation, booking, and availability operations.
 */
public class SeatDAO {

    private static final char[] ROWS = {'A', 'B', 'C', 'D', 'E', 'F'};
    private static final int COLUMNS = 6;

    /**
     * Generates 36 seats (A1–F6) for a given flight.
     */
    public void generateSeatsForFlight(int flightId) {
        String sql = "INSERT INTO seats (flight_id, seat_number, is_booked) VALUES (?, ?, FALSE)";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (char row : ROWS) {
                    for (int col = 1; col <= COLUMNS; col++) {
                        String seatNumber = "" + row + col;
                        stmt.setInt(1, flightId);
                        stmt.setString(2, seatNumber);
                        stmt.addBatch();
                    }
                }
                stmt.executeBatch();
                System.out.println("[SeatDAO] Generated 36 seats for flight " + flightId);
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error generating seats: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all seats for a given flight, ordered by seat number.
     */
    public List<Seat> getSeatsByFlightId(int flightId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE flight_id = ? ORDER BY seat_number";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, flightId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    seats.add(extractSeat(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error fetching seats: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return seats;
    }

    /**
     * Marks a seat as booked.
     */
    public boolean bookSeat(int flightId, String seatNumber) {
        String sql = "UPDATE seats SET is_booked = TRUE WHERE flight_id = ? AND seat_number = ? AND is_booked = FALSE";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, flightId);
                stmt.setString(2, seatNumber);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error booking seat: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    /**
     * Frees a previously booked seat (used during cancellation).
     */
    public boolean freeSeat(int flightId, String seatNumber) {
        String sql = "UPDATE seats SET is_booked = FALSE WHERE flight_id = ? AND seat_number = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, flightId);
                stmt.setString(2, seatNumber);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error freeing seat: " + e.getMessage());
        }
        return false;
    }

    /**
     * Checks if a seat is already booked.
     */
    public boolean isSeatBooked(int flightId, String seatNumber) {
        String sql = "SELECT is_booked FROM seats WHERE flight_id = ? AND seat_number = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, flightId);
                stmt.setString(2, seatNumber);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getBoolean("is_booked");
                }
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error checking seat: " + e.getMessage());
        }
        return true; // Default to booked if error (safe default)
    }

    /**
     * Counts the number of booked seats for a flight.
     */
    public int getBookedSeatCount(int flightId) {
        String sql = "SELECT COUNT(*) FROM seats WHERE flight_id = ? AND is_booked = TRUE";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, flightId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO] Error counting booked seats: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Helper: extracts a Seat object from a ResultSet row.
     */
    private Seat extractSeat(ResultSet rs) throws SQLException {
        return new Seat(
            rs.getInt("id"),
            rs.getInt("flight_id"),
            rs.getString("seat_number"),
            rs.getBoolean("is_booked")
        );
    }
}
