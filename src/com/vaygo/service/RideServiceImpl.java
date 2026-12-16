package com.vaygo.service;

import com.vaygo.dao.RideDAO;
import com.vaygo.exceptions.RideNotFoundException;
import com.vaygo.model.Ride;
import com.vaygo.model.RideMatchResult;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Concrete implementation of RideService.
 */
public class RideServiceImpl implements RideService {
    private final RideDAO rideDAO;
    private final NotificationService notificationService;

    public RideServiceImpl() {
        this.rideDAO = new RideDAO();
        this.notificationService = new ConsoleNotificationService();
    }

    public RideServiceImpl(RideDAO rideDAO, NotificationService notificationService) {
        this.rideDAO = rideDAO;
        this.notificationService = notificationService;
    }

    @Override
    public int publishRide(Ride ride) throws SQLException {
        // Enforce available seats matches total seats initially
        if (ride.getAvailableSeats() <= 0) {
            ride.setAvailableSeats(ride.getTotalSeats());
        }
        return rideDAO.createRide(ride);
    }

    @Override
    public Ride getRideById(int rideId) throws SQLException, RideNotFoundException {
        Ride ride = rideDAO.getRideById(rideId);
        if (ride == null) {
            throw new RideNotFoundException("Ride #" + rideId + " not found.");
        }
        return ride;
    }

    @Override
    public List<Ride> getAllActiveRides() throws SQLException {
        return rideDAO.getAllActiveRides();
    }

    @Override
    public List<Ride> searchRides(String source, String destination) throws SQLException {
        return rideDAO.searchRides(source, destination);
    }

    @Override
    public List<RideMatchResult> searchRidesSmart(String source, String destination, Timestamp departureTime) throws SQLException {
        List<Ride> allActive = rideDAO.getAllActiveRides();
        return RouteMatcher.matchRides(allActive, source, destination, departureTime);
    }

    @Override
    public List<Ride> getRidesByDriver(int driverId) throws SQLException {
        return rideDAO.getRidesByDriverId(driverId);
    }

    @Override
    public boolean completeRide(int rideId) throws SQLException {
        boolean success = rideDAO.completeRide(rideId);
        if (success) {
            Ride r = rideDAO.getRideById(rideId);
            if (r != null) {
                notificationService.notifyRideCompleted(r);
            }
        }
        return success;
    }

    @Override
    public boolean cancelRide(int rideId) throws SQLException {
        boolean success = rideDAO.updateStatus(rideId, "CANCELLED");
        if (success) {
            Ride r = rideDAO.getRideById(rideId);
            if (r != null) {
                notificationService.notifyRideCancelled(r);
            }
        }
        return success;
    }
}
