package com.vaygo.service;

import com.vaygo.exceptions.RideNotFoundException;
import com.vaygo.model.Ride;
import com.vaygo.model.RideMatchResult;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Interface defining the business operations for Ride publishing, search, and matching.
 */
public interface RideService {
    int publishRide(Ride ride) throws SQLException;
    Ride getRideById(int rideId) throws SQLException, RideNotFoundException;
    List<Ride> getAllActiveRides() throws SQLException;
    List<Ride> searchRides(String source, String destination) throws SQLException;
    List<RideMatchResult> searchRidesSmart(String source, String destination, Timestamp departureTime) throws SQLException;
    List<Ride> getRidesByDriver(int driverId) throws SQLException;
    boolean completeRide(int rideId) throws SQLException;
    boolean cancelRide(int rideId) throws SQLException;
}
