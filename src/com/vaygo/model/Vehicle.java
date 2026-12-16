package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Vehicle model representing a registered vehicle owned by a Driver.
 */
public class Vehicle {
    private int vehicleId;
    private int driverId;
    private String vehicleType; // "CAR" or "BIKE"
    private String modelName;
    private String licensePlate;
    private int capacity; // e.g. 4 for car, 1 for bike
    private String fuelType; // "PETROL", "DIESEL", "CNG", "ELECTRIC"
    private String color;
    private Timestamp createdAt;

    public Vehicle() {}

    public Vehicle(int vehicleId, int driverId, String vehicleType, String modelName,
                   String licensePlate, int capacity, String fuelType, String color) {
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.vehicleType = vehicleType;
        this.modelName = modelName;
        this.licensePlate = licensePlate;
        this.capacity = capacity;
        this.fuelType = fuelType;
        this.color = color;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("%s %s (%s) - Plate: %s [%d seats]",
                color != null ? color : "", modelName, vehicleType, licensePlate, capacity);
    }
}
