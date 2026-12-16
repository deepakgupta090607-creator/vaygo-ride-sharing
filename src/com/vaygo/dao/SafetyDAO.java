package com.vaygo.dao;

import com.vaygo.database.DBConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * SafetyDAO manages Women Safety & Campus SOS Emergency Alerts in MySQL.
 */
public class SafetyDAO {

    public static class SosAlert {
        public final int alertId;
        public final int userId;
        public final Integer rideId;
        public final String userName;
        public final String userPhone;
        public final String locationText;
        public final String status;
        public final Timestamp createdAt;

        public SosAlert(int alertId, int userId, Integer rideId, String userName, String userPhone,
                        String locationText, String status, Timestamp createdAt) {
            this.alertId = alertId;
            this.userId = userId;
            this.rideId = rideId;
            this.userName = userName;
            this.userPhone = userPhone;
            this.locationText = locationText;
            this.status = status;
            this.createdAt = createdAt;
        }
    }

    public int triggerSosAlert(int userId, Integer rideId, String locationText) throws SQLException {
        return DBConnection.executeInsert(
                "INSERT INTO sos_alerts (user_id, ride_id, location_text, status) VALUES (?, ?, ?, 'ACTIVE')",
                userId, rideId, locationText
        );
    }

    public List<SosAlert> getAllAlerts() throws SQLException {
        String sql = "SELECT s.*, u.name AS user_name, u.phone AS user_phone "
                + "FROM sos_alerts s "
                + "JOIN users u ON s.user_id = u.user_id "
                + "ORDER BY s.alert_id DESC";
        return DBConnection.queryList(sql, this::mapAlert);
    }

    public boolean updateAlertStatus(int alertId, String status) throws SQLException {
        return DBConnection.executeUpdate("UPDATE sos_alerts SET status = ? WHERE alert_id = ?", status, alertId) > 0;
    }

    private SosAlert mapAlert(ResultSet rs) throws SQLException {
        return new SosAlert(
                rs.getInt("alert_id"),
                rs.getInt("user_id"),
                (Integer) rs.getObject("ride_id"),
                rs.getString("user_name"),
                rs.getString("user_phone"),
                rs.getString("location_text"),
                rs.getString("status"),
                rs.getTimestamp("created_at")
        );
    }
}
