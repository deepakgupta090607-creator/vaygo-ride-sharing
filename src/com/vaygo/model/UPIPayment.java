package com.vaygo.model;

/**
 * UPIPayment class extending Payment.
 */
public class UPIPayment extends Payment {
    private String upiId;

    public UPIPayment() {
        super();
        setPaymentMethod("UPI");
    }

    public UPIPayment(int paymentId, int bookingId, double amount, String paymentStatus, String transactionRef, String upiId) {
        super(paymentId, bookingId, amount, "UPI", paymentStatus, transactionRef);
        this.upiId = upiId;
    }

    @Override
    public boolean processPayment() {
        // Simulates instant UPI clearance and bank confirmation reference
        setPaymentStatus("PAID");
        if (getTransactionRef() == null || getTransactionRef().isEmpty()) {
            setTransactionRef("UPI-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 9000 + 1000));
        }
        return true;
    }

    @Override
    public String getPaymentDetails() {
        return String.format("📱 UPI Payment: ₹%.2f (Ref: %s, VPA: %s) [Status: %s]",
                getAmount(), getTransactionRef(), (upiId != null ? upiId : "driver@okaxis"), getPaymentStatus());
    }

    public String getUpiId() {
        return upiId;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }
}
