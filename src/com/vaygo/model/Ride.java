package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Abstract Ride class demonstrating OOP Abstraction and Polymorphism.
 * Subclasses CarRide and BikeRide implement distinct fare and seating logic.
 */
public abstract class Ride {
    private int rideId;
    private int driverId;
    private int vehicleId;
    private String sourceLocation;
    private String destinationLocation;
    private String viaWaypoints;
    private Timestamp departureTime;
    private int totalSeats;
    private int availableSeats;
    private double totalEstimatedCost;
    private double costPerSeat;
    private String vehicleType; // "CAR" or "BIKE"
    private String status; // "SCHEDULED", "ACTIVE", "COMPLETED", "CANCELLED"
    private double distanceKm;
    private double co2SavedKg;
    private boolean womenOnly;
    private Timestamp createdAt;

    // View/Join helper fields
    private String driverName;
    private String driverPhone;
    private double driverTrustScore;
    private String vehicleModel;
    private String licensePlate;

    public Ride() {
        this.status = "SCHEDULED";
        this.distanceKm = 20.0;
        this.co2SavedKg = 0.0;
    }

    public Ride(int rideId, int driverId, int vehicleId, String sourceLocation, String destinationLocation,
                String viaWaypoints, Timestamp departureTime, int totalSeats, int availableSeats,
                double totalEstimatedCost, double costPerSeat, String vehicleType, String status,
                double distanceKm, double co2SavedKg) {
        this.rideId = rideId;
        this.driverId = driverId;
        this.vehicleId = vehicleId;
        this.sourceLocation = sourceLocation;
        this.destinationLocation = destinationLocation;
        this.viaWaypoints = viaWaypoints;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.totalEstimatedCost = totalEstimatedCost;
        this.costPerSeat = costPerSeat;
        this.vehicleType = vehicleType;
        this.status = status;
        this.distanceKm = distanceKm;
        this.co2SavedKg = co2SavedKg;
    }

    // Abstract method demonstrating Polymorphism
    public abstract double calculateCostPerSeat(int totalParticipants);

    public abstract String getRideSummary();

    // Getters and Setters
    public int getRideId() {
        return rideId;
    }

    public void setRideId(int rideId) {
        this.rideId = rideId;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getSourceLocation() {
        return sourceLocation;
    }

    public void setSourceLocation(String sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    public String getDestinationLocation() {
        return destinationLocation;
    }

    public void setDestinationLocation(String destinationLocation) {
        this.destinationLocation = destinationLocation;
    }

    public String getViaWaypoints() {
        return viaWaypoints;
    }

    public void setViaWaypoints(String viaWaypoints) {
        this.viaWaypoints = viaWaypoints;
    }

    public Timestamp getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Timestamp departureTime) {
        this.departureTime = departureTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public double getTotalEstimatedCost() {
        return totalEstimatedCost;
    }

    public void setTotalEstimatedCost(double totalEstimatedCost) {
        this.totalEstimatedCost = totalEstimatedCost;
    }

    public double getCostPerSeat() {
        return costPerSeat;
    }

    public void setCostPerSeat(double costPerSeat) {
        this.costPerSeat = costPerSeat;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public double getCo2SavedKg() {
        return co2SavedKg;
    }

    public void setCo2SavedKg(double co2SavedKg) {
        this.co2SavedKg = co2SavedKg;
    }

    public boolean isWomenOnly() {
        return womenOnly;
    }

    public void setWomenOnly(boolean womenOnly) {
        this.womenOnly = womenOnly;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public double getDriverTrustScore() {
        return driverTrustScore;
    }

    public void setDriverTrustScore(double driverTrustScore) {
        this.driverTrustScore = driverTrustScore;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    @Override
    public String toString() {
        return String.format("Ride #%d [%s]: %s -> %s (Seats: %d/%d, ₹%.2f/seat)",
                rideId, vehicleType, sourceLocation, destinationLocation, availableSeats, totalSeats, costPerSeat);
    }
}
