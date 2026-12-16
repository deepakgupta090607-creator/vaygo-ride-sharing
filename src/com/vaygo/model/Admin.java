package com.vaygo.model;

/**
 * Admin class extending User - demonstrates Inheritance & Polymorphism.
 */
public class Admin extends User {
    private String adminLevel;

    public Admin() {
        super();
        setRole("ADMIN");
        this.adminLevel = "SUPER_ADMIN";
        setVerified(true);
    }

    public Admin(int userId, String name, String email, String phone, String passwordHash,
                 String collegeName, String studentId, boolean isVerified, double trustScore, int totalRidesCompleted) {
        super(userId, name, email, phone, passwordHash, "ADMIN", collegeName, studentId, isVerified, trustScore, totalRidesCompleted);
        this.adminLevel = "CAMPUS_ADMIN";
    }

    @Override
    public void displayDashboard() {
        System.out.println("========================================");
        System.out.println("🛡️ SYSTEM & CAMPUS ADMIN DASHBOARD - VAYGO");
        System.out.println("Administrator: " + getName() + " (" + adminLevel + ")");
        System.out.println("Campus: " + getCollegeName());
        System.out.println("Privileges: User Verification, Dispute Resolution, Analytics");
        System.out.println("========================================");
    }

    @Override
    public String getRoleDescription() {
        return "Admin: Manages campus safety, verifies student identities, and tracks platform analytics.";
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }
}
