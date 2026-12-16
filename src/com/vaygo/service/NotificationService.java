package com.vaygo.service;

import com.vaygo.model.Booking;
import com.vaygo.model.Ride;

/**
 * Interface defining notification contracts for rides and bookings.
 */
public interface NotificationService {
    void notifyBookingRequest(Ride ride, Booking booking);
    void notifyBookingAccepted(Booking booking);
    void notifyBookingRejected(Booking booking);
    void notifyRideCancelled(Ride ride);
    void notifyRideCompleted(Ride ride);
}
