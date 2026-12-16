package com.vaygo.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Driver class extending User - demonstrates Inheritance & Polymorphism.
 */
public class Driver extends User {
    private List<Vehicle> vehicles;

    public Driver() {
        super();
        setRole("DRIVER");
        this.vehicles = new ArrayList<>();
    }

    public Driver(int userId, String name, String email, String phone, String passwordHash,
                  String collegeName, String studentId, boolean isVerified, double trustScore, int totalRidesCompleted) {
        super(userId, name, email, phone, passwordHash, "DRIVER", collegeName, studentId, isVerified, trustScore, totalRidesCompleted);
        this.vehicles = new ArrayList<>();
    }

    @Override
    public void displayDashboard() {
        System.out.println("========================================");
        System.out.println("🚗 DRIVER DASHBOARD - VAYGO");
        System.out.println("Welcome, " + getName() + " | Trust Score: ⭐ " + getTrustScore());
        System.out.println("College: " + getCollegeName() + " | ID: " + getStudentId());
        System.out.println("Verified: " + (isVerified() ? "✅ YES" : "⏳ Pending Verification"));
        System.out.println("Total Rides Offered & Completed: " + getTotalRidesCompleted());
        System.out.println("========================================");
    }

    @Override
    public String getRoleDescription() {
        return "Driver: Offers empty car/bike seats to college peers and shares fuel expenses.";
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }

    public void addVehicle(Vehicle vehicle) {
        if (vehicles == null) {
            vehicles = new ArrayList<>();
        }
        vehicles.add(vehicle);
    }
}
