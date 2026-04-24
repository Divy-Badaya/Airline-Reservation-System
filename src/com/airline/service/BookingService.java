package com.airline.service;

import com.airline.dao.BookingDAO;
import com.airline.dao.SeatDAO;
import com.airline.model.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Service layer for booking operations.
 * Coordinates booking creation (with seat marking) and cancellation (with seat freeing).
 */
public class BookingService {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final SeatDAO seatDAO = new SeatDAO();
    private final Random random = new Random();

    /**
     * Creates a complete booking: validates seat, creates booking record, marks seat as booked.
     * @return the Booking object if successful, null if failed
     */
    public Booking createBooking(int userId, int flightId, String seatNumber,
                                 String paymentMethod, double amountPaid) {
        // Validate seat number
        if (seatNumber == null || seatNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a seat.");
        }

        // Check if seat is already booked (prevent duplicates)
        if (seatDAO.isSeatBooked(flightId, seatNumber)) {
            throw new IllegalArgumentException("Seat " + seatNumber + " is already booked. Please choose another seat.");
        }

        // Generate unique booking code
        String bookingCode = generateBookingCode();

        // Create booking object
        Booking booking = new Booking(bookingCode, userId, flightId, seatNumber,
                                      paymentMethod, amountPaid);

        // Step 1: Mark seat as booked
        boolean seatBooked = seatDAO.bookSeat(flightId, seatNumber);
        if (!seatBooked) {
            throw new RuntimeException("Failed to reserve seat. Please try again.");
        }

        // Step 2: Create booking record
        boolean bookingCreated = bookingDAO.createBooking(booking);
        if (!bookingCreated) {
            // Rollback: free the seat if booking creation failed
            seatDAO.freeSeat(flightId, seatNumber);
            throw new RuntimeException("Failed to create booking. Please try again.");
        }

        return booking;
    }

    /**
     * Cancels a booking: updates status and frees the seat.
     * @return true if cancellation was successful
     */
    public boolean cancelBooking(int bookingId) {
        // Get booking details first
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found.");
        }
        if (!booking.isConfirmed()) {
            throw new IllegalArgumentException("Booking is already cancelled.");
        }

        // Step 1: Cancel the booking
        boolean cancelled = bookingDAO.cancelBooking(bookingId);
        if (!cancelled) {
            throw new RuntimeException("Failed to cancel booking.");
        }

        // Step 2: Free the seat
        seatDAO.freeSeat(booking.getFlightId(), booking.getSeatNumber());

        return true;
    }

    /**
     * Returns all bookings for a specific user.
     */
    public List<Booking> getUserBookings(int userId) {
        return bookingDAO.getBookingsByUserId(userId);
    }

    /**
     * Returns all bookings (for admin).
     */
    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    /**
     * Filters bookings by date and/or user email (for admin).
     */
    public List<Booking> filterBookings(LocalDate date, String userEmail) {
        return bookingDAO.filterBookings(date, userEmail);
    }

    /**
     * Returns a booking by its ID.
     */
    public Booking getBookingById(int bookingId) {
        return bookingDAO.getBookingById(bookingId);
    }

    /**
     * Returns total confirmed booking count.
     */
    public int getBookingCount() {
        return bookingDAO.getBookingCount();
    }

    /**
     * Generates a unique booking code like "BK-A3X7K9".
     */
    private String generateBookingCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder("BK-");
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
}
