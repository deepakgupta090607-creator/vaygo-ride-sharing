package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.CashPayment;
import com.vaygo.model.Payment;
import com.vaygo.model.UPIPayment;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Payment DAO demonstrating Polymorphism and Abstract class mapping.
 */
public class PaymentDAO {

    public Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        String method = rs.getString("payment_method");
        Payment payment = "CASH".equalsIgnoreCase(method) ? new CashPayment() : new UPIPayment();

        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setBookingId(rs.getInt("booking_id"));
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setTransactionRef(rs.getString("transaction_ref"));
        payment.setPaymentTime(rs.getTimestamp("payment_time"));
        return payment;
    }

    public int recordPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (booking_id, amount, payment_method, payment_status, transaction_ref) VALUES (?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                payment.getBookingId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionRef()
        );
        if (genId > 0) payment.setPaymentId(genId);
        return genId;
    }

    public Payment getPaymentByBookingId(int bookingId) throws SQLException {
        return DBConnection.queryOne(
                "SELECT * FROM payments WHERE booking_id = ? ORDER BY payment_id DESC LIMIT 1",
                this::mapResultSetToPayment,
                bookingId
        );
    }

    public boolean updatePaymentStatus(int paymentId, String status, String txnRef) throws SQLException {
        return DBConnection.executeUpdate(
                "UPDATE payments SET payment_status = ?, transaction_ref = ? WHERE payment_id = ?",
                status, txnRef, paymentId
        ) > 0;
    }
}
