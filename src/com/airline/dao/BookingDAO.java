package com.airline.dao;

import com.airline.model.Booking;
import com.airline.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking entity.
 * Handles booking creation, cancellation, and retrieval with joined flight/user data.
 */
public class BookingDAO {

    /**
     * Creates a new booking record in the database.
     */
    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (booking_code, user_id, flight_id, seat_number, " +
                     "status, payment_method, amount_paid) VALUES (?, ?, ?, ?, 'CONFIRMED', ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, booking.getBookingCode());
                stmt.setInt(2, booking.getUserId());
                stmt.setInt(3, booking.getFlightId());
                stmt.setString(4, booking.getSeatNumber());
                stmt.setString(5, booking.getPaymentMethod());
                stmt.setDouble(6, booking.getAmountPaid());

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    ResultSet keys = stmt.getGeneratedKeys();
                    if (keys.next()) {
                        booking.setId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error creating booking: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return false;
    }

    /**
     * Cancels a booking by setting its status to 'CANCELLED'.
     */
    public boolean cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND status = 'CONFIRMED'";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, bookingId);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error cancelling booking: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all bookings for a specific user, with joined flight details.
     */
    public List<Booking> getBookingsByUserId(int userId) {
        String sql = "SELECT b.*, f.airline, f.source, f.destination, f.departure_time AS flight_time, u.name AS user_name " +
            "FROM bookings b " +
            "JOIN flights f ON b.flight_id = f.id " +
            "JOIN users u ON b.user_id = u.id " +
            "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        List<Booking> bookings = new ArrayList<>();
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    bookings.add(extractBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error fetching bookings: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Retrieves all bookings in the system (for admin panel).
     */
    public List<Booking> getAllBookings() {
        String sql = "SELECT b.*, f.airline, f.source, f.destination, f.departure_time AS flight_time, u.name AS user_name " +
            "FROM bookings b " +
            "JOIN flights f ON b.flight_id = f.id " +
            "JOIN users u ON b.user_id = u.id " +
            "ORDER BY b.booking_date DESC";
        List<Booking> bookings = new ArrayList<>();
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    bookings.add(extractBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error fetching bookings: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Filters bookings by date and/or user email (for admin panel).
     */
    public List<Booking> filterBookings(LocalDate date, String userEmail) {
        StringBuilder sql = new StringBuilder(
            "SELECT b.*, f.airline, f.source, f.destination, f.departure_time AS flight_time, u.name AS user_name " +
            "FROM bookings b " +
            "JOIN flights f ON b.flight_id = f.id " +
            "JOIN users u ON b.user_id = u.id " +
            "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (date != null) {
            sql.append(" AND DATE(b.booking_date) = ?");
            params.add(Date.valueOf(date));
        }
        if (userEmail != null && !userEmail.isEmpty()) {
            sql.append(" AND LOWER(u.email) LIKE LOWER(?)");
            params.add("%" + userEmail + "%");
        }
        sql.append(" ORDER BY b.booking_date DESC");

        List<Booking> bookings = new ArrayList<>();
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    stmt.setObject(i + 1, params.get(i));
                }
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    bookings.add(extractBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error filtering bookings: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Retrieves a single booking by its ID.
     */
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT b.*, f.airline, f.source, f.destination, f.departure_time AS flight_time, u.name AS user_name " +
                     "FROM bookings b " +
                     "JOIN flights f ON b.flight_id = f.id " +
                     "JOIN users u ON b.user_id = u.id " +
                     "WHERE b.id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, bookingId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return extractBooking(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error fetching booking: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns total count of confirmed bookings.
     */
    public int getBookingCount() {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = 'CONFIRMED'";
        try {
            Connection conn = DBConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] Error counting bookings: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Extracts a Booking from a ResultSet row including joined flight/user data.
     */
    private Booking extractBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setBookingCode(rs.getString("booking_code"));
        b.setUserId(rs.getInt("user_id"));
        b.setFlightId(rs.getInt("flight_id"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setBookingDate(rs.getTimestamp("booking_date").toLocalDateTime());
        b.setStatus(rs.getString("status"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setAmountPaid(rs.getDouble("amount_paid"));

        // Joined fields
        try {
            b.setUserName(rs.getString("user_name"));
            b.setAirline(rs.getString("airline"));
            b.setSource(rs.getString("source"));
            b.setDestination(rs.getString("destination"));
            b.setDepartureTime(rs.getTimestamp("flight_time").toLocalDateTime());
        } catch (SQLException ignored) {
            // Joined fields not available in this query
        }
        return b;
    }
}
