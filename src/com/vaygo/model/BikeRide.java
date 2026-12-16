package com.vaygo.model;

import java.sql.Timestamp;

/**
 * BikeRide class extending Ride - Polymorphic cost splitting for single pillion passenger.
 */
public class BikeRide extends Ride {
    private boolean helmetProvided;

    public BikeRide() {
        super();
        setVehicleType("BIKE");
        setTotalSeats(1);
        setAvailableSeats(1);
        this.helmetProvided = true;
    }

    public BikeRide(int rideId, int driverId, int vehicleId, String sourceLocation, String destinationLocation,
                    String viaWaypoints, Timestamp departureTime, int totalSeats, int availableSeats,
                    double totalEstimatedCost, double costPerSeat, String status,
                    double distanceKm, double co2SavedKg) {
        super(rideId, driverId, vehicleId, sourceLocation, destinationLocation, viaWaypoints,
                departureTime, 1, Math.min(availableSeats, 1), totalEstimatedCost, costPerSeat,
                "BIKE", status, distanceKm, co2SavedKg);
        this.helmetProvided = true;
    }

    @Override
    public double calculateCostPerSeat(int totalParticipants) {
        // A bike has only 1 driver + 1 pillion (2 participants total).
        // Total fuel cost is split 50-50 between driver and passenger.
        return Math.round((getTotalEstimatedCost() / 2.0) * 100.0) / 100.0;
    }

    @Override
    public String getRideSummary() {
        return String.format("🏍️ Bike Pool: %s to %s | 1 Pillion Seat | Helmet Provided: %s",
                getSourceLocation(), getDestinationLocation(), (helmetProvided ? "Yes" : "No"));
    }

    public boolean isHelmetProvided() {
        return helmetProvided;
    }

    public void setHelmetProvided(boolean helmetProvided) {
        this.helmetProvided = helmetProvided;
    }
}
