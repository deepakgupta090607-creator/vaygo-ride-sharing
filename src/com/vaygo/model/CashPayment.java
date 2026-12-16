package com.vaygo.model;

/**
 * CashPayment class extending Payment.
 */
public class CashPayment extends Payment {

    public CashPayment() {
        super();
        setPaymentMethod("CASH");
    }

    public CashPayment(int paymentId, int bookingId, double amount, String paymentStatus, String transactionRef) {
        super(paymentId, bookingId, amount, "CASH", paymentStatus, transactionRef);
    }

    @Override
    public boolean processPayment() {
        // Direct peer-to-peer cash handover between passenger and driver
        setPaymentStatus("PAID");
        if (getTransactionRef() == null || getTransactionRef().isEmpty()) {
            setTransactionRef("CASH-HANDOVER-" + System.currentTimeMillis());
        }
        return true;
    }

    @Override
    public String getPaymentDetails() {
        return String.format("💵 Cash Payment: ₹%.2f (Status: %s) [Direct handover to driver]",
                getAmount(), getPaymentStatus());
    }
}
