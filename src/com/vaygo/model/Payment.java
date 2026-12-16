package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Abstract Payment class demonstrating OOP Abstraction and Polymorphism.
 */
public abstract class Payment {
    private int paymentId;
    private int bookingId;
    private double amount;
    private String paymentMethod; // "CASH", "UPI", "WALLET"
    private String paymentStatus; // "PENDING", "PAID", "REFUNDED"
    private String transactionRef;
    private Timestamp paymentTime;

    public Payment() {
        this.paymentStatus = "PENDING";
    }

    public Payment(int paymentId, int bookingId, double amount, String paymentMethod,
                   String paymentStatus, String transactionRef) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionRef = transactionRef;
    }

    // Abstract method demonstrating Polymorphism
    public abstract boolean processPayment();

    public abstract String getPaymentDetails();

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public Timestamp getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(Timestamp paymentTime) {
        this.paymentTime = paymentTime;
    }
}
