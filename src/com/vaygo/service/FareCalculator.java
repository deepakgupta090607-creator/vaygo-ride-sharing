package com.vaygo.service;

/**
 * FareCalculator implementing FareCalculatable interface.
 * Implements Polymorphic fare rules for Cars vs Bikes and dynamic cost splitting.
 */
public class FareCalculator implements FareCalculatable {
    // Base rates per KM (College Carpooling standards)
    private static final double CAR_RATE_PER_KM = 12.0; // ₹12/km base fuel & vehicle wear
    private static final double BIKE_RATE_PER_KM = 5.0;  // ₹5/km bike fuel & maintenance

    @Override
    public double calculateTripCost(double distanceKm, String vehicleType) {
        if (distanceKm <= 0) {
            distanceKm = 15.0; // default average campus commute
        }

        if ("BIKE".equalsIgnoreCase(vehicleType)) {
            return Math.round(distanceKm * BIKE_RATE_PER_KM * 100.0) / 100.0;
        } else {
            return Math.round(distanceKm * CAR_RATE_PER_KM * 100.0) / 100.0;
        }
    }

    @Override
    public double splitFare(double totalCost, int totalOccupants, String vehicleType) {
        if (totalCost <= 0) return 0.0;

        if ("BIKE".equalsIgnoreCase(vehicleType)) {
            // Bike has 1 driver + 1 passenger max. Cost split 50-50
            return Math.round((totalCost / 2.0) * 100.0) / 100.0;
        } else {
            // Car shared across driver + N passengers
            int divisor = Math.max(2, totalOccupants);
            return Math.round((totalCost / divisor) * 100.0) / 100.0;
        }
    }

    /**
     * Overloaded method: Calculate direct cost per passenger given available seats
     */
    public double splitFare(double totalCost, int availableSeats) {
        int totalOccupants = availableSeats + 1; // including driver
        return Math.round((totalCost / totalOccupants) * 100.0) / 100.0;
    }
}
