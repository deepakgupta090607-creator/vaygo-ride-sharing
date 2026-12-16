package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Abstract User class demonstrating OOP Abstraction and Encapsulation.
 * Base class for Driver, Passenger, and Admin.
 */
public abstract class User {
    private int userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private String role; // "DRIVER", "PASSENGER", "ADMIN"
    private String collegeName;
    private String studentId;
    private boolean isVerified;
    private double trustScore; // 1.00 to 5.00
    private int totalRidesCompleted;
    private String gender = "OTHER";
    private String emergencyContact = "1091";
    private Timestamp createdAt;

    public User() {
        this.collegeName = "Chitkara University";
        this.trustScore = 5.0;
        this.isVerified = false;
        this.totalRidesCompleted = 0;
    }

    public User(int userId, String name, String email, String phone, String passwordHash, String role,
                String collegeName, String studentId, boolean isVerified, double trustScore, int totalRidesCompleted) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.collegeName = collegeName;
        this.studentId = studentId;
        this.isVerified = isVerified;
        this.trustScore = trustScore;
        this.totalRidesCompleted = totalRidesCompleted;
    }

    // Abstract method demonstrating OOP Polymorphism
    public abstract void displayDashboard();

    public abstract String getRoleDescription();

    // Getters and Setters with Encapsulation
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : "";
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public double getTrustScore() {
        return trustScore;
    }

    public void setTrustScore(double trustScore) {
        this.trustScore = Math.max(1.0, Math.min(5.0, trustScore));
    }

    public int getTotalRidesCompleted() {
        return totalRidesCompleted;
    }

    public void setTotalRidesCompleted(int totalRidesCompleted) {
        this.totalRidesCompleted = totalRidesCompleted;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = (gender != null && !gender.isBlank()) ? gender : "OTHER";
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = (emergencyContact != null && !emergencyContact.isBlank()) ? emergencyContact : "1091";
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("[%s] #%d %s (%s) - Trust: %.2f", role, userId, name, email, trustScore);
    }
}
