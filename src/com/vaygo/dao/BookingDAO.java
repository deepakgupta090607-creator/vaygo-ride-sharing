package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.exceptions.BookingException;
import com.vaygo.exceptions.SeatUnavailableException;
import com.vaygo.model.Booking;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Booking DAO demonstrating JDBC ACID Transactions, Rollback, and Row Locking.
 */
public class BookingDAO {

    private static final String BOOKING_JOIN_SELECT =
            "SELECT b.*, "
            + "p.name AS passenger_name, p.phone AS passenger_phone, p.trust_score AS passenger_trust_score, "
            + "d.name AS driver_name, d.phone AS driver_phone, "
            + "r.source_location, r.destination_location, r.departure_time, r.distance_km, "
            + "v.model_name AS vehicle_model, v.license_plate "
            + "FROM bookings b "
            + "LEFT JOIN users p ON b.passenger_id = p.user_id "
            + "JOIN rides r ON b.ride_id = r.ride_id "
            + "LEFT JOIN users d ON r.driver_id = d.user_id "
            + "LEFT JOIN vehicles v ON r.vehicle_id = v.vehicle_id ";

    public Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setRideId(rs.getInt("ride_id"));
        b.setPassengerId(rs.getInt("passenger_id"));
        b.setSeatsRequested(rs.getInt("seats_requested"));
        b.setPickupPoint(rs.getString("pickup_point"));
        b.setDropPoint(rs.getString("drop_point"));
        b.setStatus(rs.getString("status"));
        b.setFareAmount(rs.getDouble("fare_amount"));
        b.setCreatedAt(rs.getTimestamp("created_at"));

        try { b.setPassengerName(rs.getString("passenger_name")); } catch (SQLException ignored) {}
        try { b.setPassengerPhone(rs.getString("passenger_phone")); } catch (SQLException ignored) {}
        try { b.setPassengerTrustScore(rs.getDouble("passenger_trust_score")); } catch (SQLException ignored) {}
        try { b.setDriverName(rs.getString("driver_name")); } catch (SQLException ignored) {}
        try { b.setDriverPhone(rs.getString("driver_phone")); } catch (SQLException ignored) {}
        try { b.setRideSource(rs.getString("source_location")); } catch (SQLException ignored) {}
        try { b.setRideDestination(rs.getString("destination_location")); } catch (SQLException ignored) {}
        try { b.setDepartureTime(rs.getTimestamp("departure_time")); } catch (SQLException ignored) {}
        try { b.setVehicleModel(rs.getString("vehicle_model")); } catch (SQLException ignored) {}
        try { b.setVehiclePlate(rs.getString("license_plate")); } catch (SQLException ignored) {}
        try { b.setDistanceKm(rs.getDouble("distance_km")); } catch (SQLException ignored) {}

        return b;
    }

    public int createBooking(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (ride_id, passenger_id, seats_requested, pickup_point, drop_point, status, fare_amount) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                booking.getRideId(),
                booking.getPassengerId(),
                booking.getSeatsRequested(),
                booking.getPickupPoint(),
                booking.getDropPoint(),
                booking.getStatus() != null ? booking.getStatus() : "PENDING",
                booking.getFareAmount()
        );
        if (genId > 0) booking.setBookingId(genId);
        return genId;
    }

    public Booking getBookingById(int bookingId) throws SQLException {
        return DBConnection.queryOne(BOOKING_JOIN_SELECT + "WHERE b.booking_id = ?", this::mapResultSetToBooking, bookingId);
    }

    public List<Booking> getBookingsByPassengerId(int passengerId) throws SQLException {
        return DBConnection.queryList(
                BOOKING_JOIN_SELECT + "WHERE b.passenger_id = ? ORDER BY b.booking_id DESC",
                this::mapResultSetToBooking,
                passengerId
        );
    }

    public List<Booking> getBookingsForDriverRides(int driverId) throws SQLException {
        return DBConnection.queryList(
                BOOKING_JOIN_SELECT + "WHERE r.driver_id = ? ORDER BY b.booking_id DESC",
                this::mapResultSetToBooking,
                driverId
        );
    }

    /**
     * Accepts a booking inside an ACID transaction with row locking (FOR UPDATE).
     */
    public boolean acceptBookingTransaction(int bookingId) throws SQLException, BookingException {
        try {
            return DBConnection.runInTransaction(conn -> {
                int rideId;
                int seatsRequested;
                String currentStatus;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT ride_id, seats_requested, status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException(new BookingException("Booking #" + bookingId + " not found."));
                        }
                        rideId = rs.getInt("ride_id");
                        seatsRequested = rs.getInt("seats_requested");
                        currentStatus = rs.getString("status");
                    }
                }

                if (!"PENDING".equalsIgnoreCase(currentStatus)) {
                    throw new RuntimeException(new BookingException("Booking is already " + currentStatus));
                }

                int availableSeats;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT available_seats FROM rides WHERE ride_id = ? FOR UPDATE")) {
                    ps.setInt(1, rideId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException(new BookingException("Ride #" + rideId + " not found."));
                        }
                        availableSeats = rs.getInt("available_seats");
                    }
                }

                if (availableSeats < seatsRequested) {
                    throw new RuntimeException(new SeatUnavailableException(
                            "Not enough seats available. Requested: " + seatsRequested + ", Available: " + availableSeats));
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET status = 'ACCEPTED' WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rides SET available_seats = available_seats - ? WHERE ride_id = ?")) {
                    ps.setInt(1, seatsRequested);
                    ps.setInt(2, rideId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO payments (booking_id, amount, payment_method, payment_status, transaction_ref) "
                        + "SELECT booking_id, fare_amount, 'UPI', 'PENDING', CONCAT('TXN-VAYGO-', booking_id, '-', UNIX_TIMESTAMP()) "
                        + "FROM bookings WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }

                return true;
            });
        } catch (RuntimeException ex) {
            if (ex.getCause() instanceof BookingException) {
                throw (BookingException) ex.getCause();
            }
            throw ex;
        }
    }

    public boolean rejectBooking(int bookingId) throws SQLException {
        return DBConnection.executeUpdate(
                "UPDATE bookings SET status = 'REJECTED' WHERE booking_id = ? AND status = 'PENDING'",
                bookingId
        ) > 0;
    }

    public boolean cancelBooking(int bookingId) throws SQLException {
        return DBConnection.runInTransaction(conn -> {
            int rideId = 0;
            int seats = 0;
            String status = null;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ride_id, seats_requested, status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        rideId = rs.getInt("ride_id");
                        seats = rs.getInt("seats_requested");
                        status = rs.getString("status");
                    }
                }
            }

            if (status == null || "CANCELLED".equals(status) || "REJECTED".equals(status)) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?")) {
                ps.setInt(1, bookingId);
                ps.executeUpdate();
            }

            if ("ACCEPTED".equalsIgnoreCase(status)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rides SET available_seats = available_seats + ? WHERE ride_id = ?")) {
                    ps.setInt(1, seats);
                    ps.setInt(2, rideId);
                    ps.executeUpdate();
                }
            }
            return true;
        });
    }

    public List<Booking> getAllBookings() throws SQLException {
        return DBConnection.queryList(BOOKING_JOIN_SELECT + "ORDER BY b.booking_id DESC", this::mapResultSetToBooking);
    }
}
