package com.vaygo.service;

/**
 * Interface defining fare calculation contract.
 */
public interface FareCalculatable {
    double calculateTripCost(double distanceKm, String vehicleType);
    double splitFare(double totalCost, int totalOccupants, String vehicleType);
}
