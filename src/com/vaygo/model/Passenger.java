package com.vaygo.model;

/**
 * Passenger class extending User - demonstrates Inheritance & Polymorphism.
 */
public class Passenger extends User {

    public Passenger() {
        super();
        setRole("PASSENGER");
    }

    public Passenger(int userId, String name, String email, String phone, String passwordHash,
                     String collegeName, String studentId, boolean isVerified, double trustScore, int totalRidesCompleted) {
        super(userId, name, email, phone, passwordHash, "PASSENGER", collegeName, studentId, isVerified, trustScore, totalRidesCompleted);
    }

    @Override
    public void displayDashboard() {
        System.out.println("========================================");
        System.out.println("🎒 PASSENGER DASHBOARD - VAYGO");
        System.out.println("Welcome, " + getName() + " | Trust Score: ⭐ " + getTrustScore());
        System.out.println("College: " + getCollegeName() + " | ID: " + getStudentId());
        System.out.println("Verified Student: " + (isVerified() ? "✅ YES" : "⏳ Pending Verification"));
        System.out.println("Total Rides Shared: " + getTotalRidesCompleted());
        System.out.println("========================================");
    }

    @Override
    public String getRoleDescription() {
        return "Passenger: Searches and books shared rides to reduce travel expenses.";
    }
}
