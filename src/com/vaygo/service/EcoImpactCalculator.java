package com.vaygo.service;

/**
 * EcoImpactCalculator: Tracks estimated fuel and CO2 emissions saved through carpooling.
 */
public class EcoImpactCalculator {
    // Configurable assumptions:
    // Average car fuel economy: 15 km/liter petrol
    // CO2 emission factor: ~2.31 kg CO2 per liter of petrol burned
    // Average bike fuel economy: 45 km/liter petrol
    private static final double CAR_KM_PER_LITER = 15.0;
    private static final double BIKE_KM_PER_LITER = 45.0;
    private static final double KG_CO2_PER_LITER_PETROL = 2.31;

    /**
     * Calculates CO2 emissions prevented by sharing a ride instead of passengers driving separate vehicles.
     * @param distanceKm one-way trip distance
     * @param passengerCount number of passengers sharing the ride
     * @param vehicleType "CAR" or "BIKE"
     * @return kg of CO2 saved
     */
    public static double calculateCO2SavedKg(double distanceKm, int passengerCount, String vehicleType) {
        if (passengerCount <= 0 || distanceKm <= 0) return 0.0;

        double kmPerLiter = "BIKE".equalsIgnoreCase(vehicleType) ? BIKE_KM_PER_LITER : CAR_KM_PER_LITER;
        // Each passenger who pooled avoided driving a separate personal vehicle
        double litersSaved = (distanceKm / kmPerLiter) * passengerCount;
        double co2Saved = litersSaved * KG_CO2_PER_LITER_PETROL;
        return Math.round(co2Saved * 100.0) / 100.0;
    }

    /**
     * Calculates estimated fuel in liters saved.
     */
    public static double calculateFuelSavedLiters(double distanceKm, int passengerCount, String vehicleType) {
        if (passengerCount <= 0 || distanceKm <= 0) return 0.0;
        double kmPerLiter = "BIKE".equalsIgnoreCase(vehicleType) ? BIKE_KM_PER_LITER : CAR_KM_PER_LITER;
        double liters = (distanceKm / kmPerLiter) * passengerCount;
        return Math.round(liters * 100.0) / 100.0;
    }
}
