package com.vaygo.service;

import com.vaygo.model.Booking;
import com.vaygo.model.Ride;

/**
 * Concrete implementation of NotificationService.
 */
public class ConsoleNotificationService implements NotificationService {

    @Override
    public void notifyBookingRequest(Ride ride, Booking booking) {
        System.out.println("\n🔔 [NOTIFICATION TO DRIVER #" + ride.getDriverId() + "]");
        System.out.println("   New booking request from passenger #" + booking.getPassengerId() +
                " (" + booking.getSeatsRequested() + " seat) for ride " + ride.getSourceLocation() + " -> " + ride.getDestinationLocation());
    }

    @Override
    public void notifyBookingAccepted(Booking booking) {
        System.out.println("\n🎉 [NOTIFICATION TO PASSENGER #" + booking.getPassengerId() + "]");
        System.out.println("   Your booking #" + booking.getBookingId() + " was ACCEPTED! Fare: ₹" + booking.getFareAmount());
    }

    @Override
    public void notifyBookingRejected(Booking booking) {
        System.out.println("\n⚠️ [NOTIFICATION TO PASSENGER #" + booking.getPassengerId() + "]");
        System.out.println("   Your booking #" + booking.getBookingId() + " was rejected by driver.");
    }

    @Override
    public void notifyRideCancelled(Ride ride) {
        System.out.println("\n❌ [RIDE ALERT]");
        System.out.println("   Ride #" + ride.getRideId() + " has been cancelled.");
    }

    @Override
    public void notifyRideCompleted(Ride ride) {
        System.out.println("\n🏁 [RIDE COMPLETED]");
        System.out.println("   Ride #" + ride.getRideId() + " has arrived at " + ride.getDestinationLocation() + ".");
    }
}
