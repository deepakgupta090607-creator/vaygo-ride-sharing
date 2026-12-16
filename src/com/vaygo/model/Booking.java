package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Booking model representing a ride reservation requested by a Passenger.
 */
public class Booking {
    private int bookingId;
    private int rideId;
    private int passengerId;
    private int seatsRequested;
    private String pickupPoint;
    private String dropPoint;
    private String status; // "PENDING", "ACCEPTED", "REJECTED", "CANCELLED", "COMPLETED"
    private double fareAmount;
    private Timestamp createdAt;

    // View/Joined fields for rich UI displays
    private String passengerName;
    private String passengerPhone;
    private double passengerTrustScore;
    private String driverName;
    private String driverPhone;
    private String rideSource;
    private String rideDestination;
    private Timestamp departureTime;
    private String vehicleModel;
    private String vehiclePlate;

    public Booking() {
        this.seatsRequested = 1;
        this.status = "PENDING";
    }

    public Booking(int bookingId, int rideId, int passengerId, int seatsRequested,
                   String pickupPoint, String dropPoint, String status, double fareAmount) {
        this.bookingId = bookingId;
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.seatsRequested = seatsRequested;
        this.pickupPoint = pickupPoint;
        this.dropPoint = dropPoint;
        this.status = status;
        this.fareAmount = fareAmount;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getRideId() {
        return rideId;
    }

    public void setRideId(int rideId) {
        this.rideId = rideId;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public int getSeatsRequested() {
        return seatsRequested;
    }

    public void setSeatsRequested(int seatsRequested) {
        this.seatsRequested = seatsRequested;
    }

    public String getPickupPoint() {
        return pickupPoint;
    }

    public void setPickupPoint(String pickupPoint) {
        this.pickupPoint = pickupPoint;
    }

    public String getDropPoint() {
        return dropPoint;
    }

    public void setDropPoint(String dropPoint) {
        this.dropPoint = dropPoint;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getFareAmount() {
        return fareAmount;
    }

    public void setFareAmount(double fareAmount) {
        this.fareAmount = fareAmount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public void setPassengerPhone(String passengerPhone) {
        this.passengerPhone = passengerPhone;
    }

    public double getPassengerTrustScore() {
        return passengerTrustScore;
    }

    public void setPassengerTrustScore(double passengerTrustScore) {
        this.passengerTrustScore = passengerTrustScore;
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

    public String getRideSource() {
        return rideSource;
    }

    public void setRideSource(String rideSource) {
        this.rideSource = rideSource;
    }

    public String getRideDestination() {
        return rideDestination;
    }

    public void setRideDestination(String rideDestination) {
        this.rideDestination = rideDestination;
    }

    public Timestamp getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Timestamp departureTime) {
        this.departureTime = departureTime;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }

    // Joined from rides table for CO₂ calculation
    private double distanceKm;

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    @Override
    public String toString() {
        return String.format("Booking #%d [Ride #%d]: %s -> %s (%d seat, ₹%.2f) [%s]",
                bookingId, rideId, pickupPoint, dropPoint, seatsRequested, fareAmount, status);
    }
}
