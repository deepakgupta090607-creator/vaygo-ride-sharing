package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.BikeRide;
import com.vaygo.model.CarRide;
import com.vaygo.model.Ride;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Ride DAO demonstrating SQL Joins, Polymorphic instantiation, and ACID Transactions.
 */
public class RideDAO {

    private static final String RIDE_JOIN_SELECT =
            "SELECT r.*, u.name AS driver_name, u.phone AS driver_phone, u.trust_score AS driver_trust_score, "
            + "v.model_name AS vehicle_model, v.license_plate "
            + "FROM rides r "
            + "JOIN users u ON r.driver_id = u.user_id "
            + "JOIN vehicles v ON r.vehicle_id = v.vehicle_id ";

    public Ride mapResultSetToRide(ResultSet rs) throws SQLException {
        String vehicleType = rs.getString("vehicle_type");
        Ride ride = "BIKE".equalsIgnoreCase(vehicleType) ? new BikeRide() : new CarRide();

        ride.setRideId(rs.getInt("ride_id"));
        ride.setDriverId(rs.getInt("driver_id"));
        ride.setVehicleId(rs.getInt("vehicle_id"));
        ride.setSourceLocation(rs.getString("source_location"));
        ride.setDestinationLocation(rs.getString("destination_location"));
        ride.setViaWaypoints(rs.getString("via_waypoints"));
        ride.setDepartureTime(rs.getTimestamp("departure_time"));
        ride.setTotalSeats(rs.getInt("total_seats"));
        ride.setAvailableSeats(rs.getInt("available_seats"));
        ride.setTotalEstimatedCost(rs.getDouble("total_estimated_cost"));
        ride.setCostPerSeat(rs.getDouble("cost_per_seat"));
        ride.setVehicleType(vehicleType);
        ride.setStatus(rs.getString("status"));
        ride.setDistanceKm(rs.getDouble("distance_km"));
        ride.setCo2SavedKg(rs.getDouble("co2_saved_kg"));
        try { ride.setWomenOnly(rs.getBoolean("women_only")); } catch (SQLException ignored) {}
        ride.setCreatedAt(rs.getTimestamp("created_at"));

        try { ride.setDriverName(rs.getString("driver_name")); } catch (SQLException ignored) {}
        try { ride.setDriverPhone(rs.getString("driver_phone")); } catch (SQLException ignored) {}
        try { ride.setDriverTrustScore(rs.getDouble("driver_trust_score")); } catch (SQLException ignored) {}
        try { ride.setVehicleModel(rs.getString("vehicle_model")); } catch (SQLException ignored) {}
        try { ride.setLicensePlate(rs.getString("license_plate")); } catch (SQLException ignored) {}

        return ride;
    }

    public int createRide(Ride ride) throws SQLException {
        String sql = "INSERT INTO rides (driver_id, vehicle_id, source_location, destination_location, "
                + "via_waypoints, departure_time, total_seats, available_seats, total_estimated_cost, "
                + "cost_per_seat, vehicle_type, status, distance_km, co2_saved_kg, women_only) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                ride.getDriverId(),
                ride.getVehicleId(),
                ride.getSourceLocation(),
                ride.getDestinationLocation(),
                ride.getViaWaypoints(),
                ride.getDepartureTime(),
                ride.getTotalSeats(),
                ride.getAvailableSeats(),
                ride.getTotalEstimatedCost(),
                ride.getCostPerSeat(),
                ride.getVehicleType(),
                ride.getStatus(),
                ride.getDistanceKm(),
                ride.getCo2SavedKg(),
                ride.isWomenOnly()
        );
        if (genId > 0) ride.setRideId(genId);
        return genId;
    }

    public Ride getRideById(int rideId) throws SQLException {
        return DBConnection.queryOne(RIDE_JOIN_SELECT + "WHERE r.ride_id = ?", this::mapResultSetToRide, rideId);
    }

    public List<Ride> getAllActiveRides() throws SQLException {
        return DBConnection.queryList(
                RIDE_JOIN_SELECT + "WHERE r.status IN ('SCHEDULED', 'ACTIVE') AND r.available_seats > 0 ORDER BY r.departure_time ASC",
                this::mapResultSetToRide
        );
    }

    public List<Ride> getRidesByDriverId(int driverId) throws SQLException {
        return DBConnection.queryList(
                RIDE_JOIN_SELECT + "WHERE r.driver_id = ? ORDER BY r.ride_id DESC",
                this::mapResultSetToRide,
                driverId
        );
    }

    /**
     * Method Overloading 1: Search by source & destination keywords.
     */
    public List<Ride> searchRides(String source, String destination) throws SQLException {
        String src = "%" + source.trim() + "%";
        String dst = "%" + destination.trim() + "%";
        String sql = RIDE_JOIN_SELECT
                + "WHERE r.status = 'SCHEDULED' AND r.available_seats > 0 "
                + "AND (r.source_location LIKE ? OR r.via_waypoints LIKE ?) "
                + "AND (r.destination_location LIKE ? OR r.via_waypoints LIKE ?)";
        return DBConnection.queryList(sql, this::mapResultSetToRide, src, src, dst, dst);
    }

    /**
     * Method Overloading 2: Search with vehicle type filter and max fare cap.
     */
    public List<Ride> searchRides(String source, String destination, String vehicleType, double maxFare) throws SQLException {
        String src = "%" + source.trim() + "%";
        String dst = "%" + destination.trim() + "%";
        boolean filterType = vehicleType != null && !vehicleType.equalsIgnoreCase("ALL");

        String sql = RIDE_JOIN_SELECT
                + "WHERE r.status = 'SCHEDULED' AND r.available_seats > 0 "
                + "AND (r.source_location LIKE ? OR r.via_waypoints LIKE ?) "
                + "AND (r.destination_location LIKE ? OR r.via_waypoints LIKE ?) "
                + "AND r.cost_per_seat <= ?"
                + (filterType ? " AND r.vehicle_type = ?" : "");

        if (filterType) {
            return DBConnection.queryList(sql, this::mapResultSetToRide, src, src, dst, dst, maxFare, vehicleType.toUpperCase());
        }
        return DBConnection.queryList(sql, this::mapResultSetToRide, src, src, dst, dst, maxFare);
    }

    /**
     * Completes a ride in an ACID transaction: updates ride status, CO2 saved, bookings, and driver stats.
     */
    public boolean completeRide(int rideId) throws SQLException {
        return DBConnection.runInTransaction(conn -> {
            int passengers = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM bookings WHERE ride_id = ? AND status = 'ACCEPTED'")) {
                ps.setInt(1, rideId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) passengers = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rides SET status = 'COMPLETED', co2_saved_kg = distance_km * 0.12 * ? WHERE ride_id = ?")) {
                ps.setInt(1, Math.max(passengers, 1));
                ps.setInt(2, rideId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET status = 'COMPLETED' WHERE ride_id = ? AND status = 'ACCEPTED'")) {
                ps.setInt(1, rideId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users u JOIN rides r ON u.user_id = r.driver_id "
                    + "SET u.total_rides_completed = u.total_rides_completed + 1 WHERE r.ride_id = ?")) {
                ps.setInt(1, rideId);
                ps.executeUpdate();
            }
            return true;
        });
    }

    public boolean updateStatus(int rideId, String status) throws SQLException {
        return DBConnection.executeUpdate("UPDATE rides SET status = ? WHERE ride_id = ?", status, rideId) > 0;
    }

    public List<Ride> getAllRides() throws SQLException {
        return DBConnection.queryList(RIDE_JOIN_SELECT + "ORDER BY r.ride_id DESC", this::mapResultSetToRide);
    }
}
