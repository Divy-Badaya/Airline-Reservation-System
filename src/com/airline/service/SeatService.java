package com.airline.service;

import com.airline.dao.SeatDAO;
import com.airline.model.Seat;

import java.util.List;

/**
 * Service layer for seat operations.
 * Provides seat layout data and availability checks.
 */
public class SeatService {

    private final SeatDAO seatDAO = new SeatDAO();

    // Seat layout constants
    public static final char[] ROWS = {'A', 'B', 'C', 'D', 'E', 'F'};
    public static final int COLUMNS = 6;
    public static final int AISLE_AFTER_COL = 3; // Aisle gap between col 3 and col 4

    /**
     * Returns all seats for a flight.
     */
    public List<Seat> getSeatsByFlightId(int flightId) {
        return seatDAO.getSeatsByFlightId(flightId);
    }

    /**
     * Checks if a specific seat is booked.
     */
    public boolean isSeatBooked(int flightId, String seatNumber) {
        return seatDAO.isSeatBooked(flightId, seatNumber);
    }

    /**
     * Books a seat.
     */
    public boolean bookSeat(int flightId, String seatNumber) {
        return seatDAO.bookSeat(flightId, seatNumber);
    }

    /**
     * Frees a seat (during cancellation).
     */
    public boolean freeSeat(int flightId, String seatNumber) {
        return seatDAO.freeSeat(flightId, seatNumber);
    }

    /**
     * Returns the count of booked seats for a flight.
     */
    public int getBookedSeatCount(int flightId) {
        return seatDAO.getBookedSeatCount(flightId);
    }

    /**
     * Returns available seat count.
     */
    public int getAvailableSeatCount(int flightId, int totalSeats) {
        return totalSeats - seatDAO.getBookedSeatCount(flightId);
    }
}
