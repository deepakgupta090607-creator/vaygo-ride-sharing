package com.vaygo.service;

import com.vaygo.exceptions.BookingException;
import com.vaygo.model.Booking;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface defining the business operations for ride reservations and lifecycle.
 */
public interface BookingService {
    Booking requestBooking(int rideId, int passengerId, int seats, String pickup, String drop) throws SQLException, BookingException;
    boolean acceptBooking(int bookingId) throws SQLException, BookingException;
    boolean rejectBooking(int bookingId) throws SQLException;
    boolean cancelBooking(int bookingId) throws SQLException;
    List<Booking> getPassengerBookings(int passengerId) throws SQLException;
    List<Booking> getDriverIncomingBookings(int driverId) throws SQLException;
}
