package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.Vehicle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Vehicle DAO for managing driver vehicle records in MySQL.
 */
public class VehicleDAO {

    public Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setDriverId(rs.getInt("driver_id"));
        v.setVehicleType(rs.getString("vehicle_type"));
        v.setModelName(rs.getString("model_name"));
        v.setLicensePlate(rs.getString("license_plate"));
        v.setCapacity(rs.getInt("capacity"));
        v.setFuelType(rs.getString("fuel_type"));
        v.setColor(rs.getString("color"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        return v;
    }

    public int addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (driver_id, vehicle_type, model_name, license_plate, capacity, fuel_type, color) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                vehicle.getDriverId(),
                vehicle.getVehicleType(),
                vehicle.getModelName(),
                vehicle.getLicensePlate(),
                vehicle.getCapacity(),
                vehicle.getFuelType(),
                vehicle.getColor()
        );
        if (genId > 0) vehicle.setVehicleId(genId);
        return genId;
    }

    public List<Vehicle> getVehiclesByDriverId(int driverId) throws SQLException {
        return DBConnection.queryList(
                "SELECT * FROM vehicles WHERE driver_id = ? ORDER BY vehicle_id DESC",
                this::mapResultSetToVehicle,
                driverId
        );
    }

    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        return DBConnection.queryOne(
                "SELECT * FROM vehicles WHERE vehicle_id = ?",
                this::mapResultSetToVehicle,
                vehicleId
        );
    }
}
