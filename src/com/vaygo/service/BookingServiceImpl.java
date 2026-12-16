package com.vaygo.service;

import com.vaygo.dao.BookingDAO;
import com.vaygo.dao.RideDAO;
import com.vaygo.exceptions.BookingException;
import com.vaygo.exceptions.SeatUnavailableException;
import com.vaygo.model.Booking;
import com.vaygo.model.Ride;

import java.sql.SQLException;
import java.util.List;

/**
 * Concrete implementation of BookingService.
 */
public class BookingServiceImpl implements BookingService {
    private final BookingDAO bookingDAO;
    private final RideDAO rideDAO;
    private final NotificationService notificationService;

    public BookingServiceImpl() {
        this.bookingDAO = new BookingDAO();
        this.rideDAO = new RideDAO();
        this.notificationService = new ConsoleNotificationService();
    }

    public BookingServiceImpl(BookingDAO bookingDAO, RideDAO rideDAO, NotificationService notificationService) {
        this.bookingDAO = bookingDAO;
        this.rideDAO = rideDAO;
        this.notificationService = notificationService;
    }

    @Override
    public Booking requestBooking(int rideId, int passengerId, int seats, String pickup, String drop)
            throws SQLException, BookingException {
        Ride ride = rideDAO.getRideById(rideId);
        if (ride == null) {
            throw new BookingException("Ride not found.");
        }
        if (ride.getDriverId() == passengerId) {
            throw new BookingException("You cannot book your own ride as a passenger!");
        }
        if (!"SCHEDULED".equalsIgnoreCase(ride.getStatus()) && !"ACTIVE".equalsIgnoreCase(ride.getStatus())) {
            throw new BookingException("This ride is no longer open for booking (Status: " + ride.getStatus() + ")");
        }
        if (ride.getAvailableSeats() < seats) {
            throw new SeatUnavailableException("Not enough seats available. Requested: " + seats + ", Available: " + ride.getAvailableSeats());
        }

        double totalFare = ride.getCostPerSeat() * seats;
        Booking booking = new Booking();
        booking.setRideId(rideId);
        booking.setPassengerId(passengerId);
        booking.setSeatsRequested(seats);
        booking.setPickupPoint(pickup != null ? pickup : ride.getSourceLocation());
        booking.setDropPoint(drop != null ? drop : ride.getDestinationLocation());
        booking.setStatus("PENDING");
        booking.setFareAmount(totalFare);

        int bookingId = bookingDAO.createBooking(booking);
        if (bookingId > 0) {
            booking.setBookingId(bookingId);
            notificationService.notifyBookingRequest(ride, booking);
            return booking;
        } else {
            throw new BookingException("Failed to create booking.");
        }
    }

    @Override
    public boolean acceptBooking(int bookingId) throws SQLException, BookingException {
        boolean success = bookingDAO.acceptBookingTransaction(bookingId);
        if (success) {
            Booking b = bookingDAO.getBookingById(bookingId);
            if (b != null) {
                notificationService.notifyBookingAccepted(b);
            }
        }
        return success;
    }

    @Override
    public boolean rejectBooking(int bookingId) throws SQLException {
        boolean success = bookingDAO.rejectBooking(bookingId);
        if (success) {
            Booking b = bookingDAO.getBookingById(bookingId);
            if (b != null) {
                notificationService.notifyBookingRejected(b);
            }
        }
        return success;
    }

    @Override
    public boolean cancelBooking(int bookingId) throws SQLException {
        return bookingDAO.cancelBooking(bookingId);
    }

    @Override
    public List<Booking> getPassengerBookings(int passengerId) throws SQLException {
        return bookingDAO.getBookingsByPassengerId(passengerId);
    }

    @Override
    public List<Booking> getDriverIncomingBookings(int driverId) throws SQLException {
        return bookingDAO.getBookingsForDriverRides(driverId);
    }
}
