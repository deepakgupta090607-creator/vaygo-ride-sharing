package com.vaygo.model;

import java.sql.Timestamp;

/**
 * CarRide class extending Ride - Polymorphic cost splitting for 3-6 passengers.
 */
public class CarRide extends Ride {
    private boolean acAvailable;
    private int luggageCapacityBags;

    public CarRide() {
        super();
        setVehicleType("CAR");
        this.acAvailable = true;
        this.luggageCapacityBags = 2;
    }

    public CarRide(int rideId, int driverId, int vehicleId, String sourceLocation, String destinationLocation,
                   String viaWaypoints, Timestamp departureTime, int totalSeats, int availableSeats,
                   double totalEstimatedCost, double costPerSeat, String status,
                   double distanceKm, double co2SavedKg) {
        super(rideId, driverId, vehicleId, sourceLocation, destinationLocation, viaWaypoints,
                departureTime, totalSeats, availableSeats, totalEstimatedCost, costPerSeat,
                "CAR", status, distanceKm, co2SavedKg);
        this.acAvailable = true;
        this.luggageCapacityBags = 2;
    }

    @Override
    public double calculateCostPerSeat(int totalParticipants) {
        if (totalParticipants <= 0) {
            return getTotalEstimatedCost();
        }
        // Equal split among all occupants (driver + passengers)
        return Math.round((getTotalEstimatedCost() / totalParticipants) * 100.0) / 100.0;
    }

    @Override
    public String getRideSummary() {
        return String.format("🚗 Car Pool: %s to %s via %s | Capacity: %d seats | AC: %s",
                getSourceLocation(), getDestinationLocation(),
                getViaWaypoints() != null ? getViaWaypoints() : "Direct",
                getTotalSeats(), (acAvailable ? "Yes" : "No"));
    }

    public boolean isAcAvailable() {
        return acAvailable;
    }

    public void setAcAvailable(boolean acAvailable) {
        this.acAvailable = acAvailable;
    }

    public int getLuggageCapacityBags() {
        return luggageCapacityBags;
    }

    public void setLuggageCapacityBags(int luggageCapacityBags) {
        this.luggageCapacityBags = luggageCapacityBags;
    }
}
