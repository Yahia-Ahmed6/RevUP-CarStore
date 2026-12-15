package com.revup.dao;

import com.revup.config.DBConnection;
import com.revup.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                vehicles.add(mapVehicle(rs));
            }
        }

        return vehicles;
    }


    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapVehicle(rs);
                }
            }
        }

        return null;
    }

    public void addVehicle(Vehicle vehicle) throws SQLException {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        String sql = """
                INSERT INTO vehicles (
                    vehicle_type, brand, model, year,
                    price, color, available,
                    number_of_passenger, transmission_type,
                    fuel_type, bike_type, has_gears,
                    number_of_gears, engine_capacity, image_path
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING vehicle_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            fillVehicleParameters(statement, vehicle);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    vehicle.setVehicleId(rs.getInt("vehicle_id"));
                }
            }
        }
    }

    public boolean updateVehicle(Vehicle vehicle) throws SQLException {
        if (vehicle == null || vehicle.getVehicleId() <= 0 || !vehicle.isAvailable()) {
            throw new IllegalArgumentException("Invalid vehicle");
        }

        String sql = """
                UPDATE vehicles SET
                    vehicle_type = ?,
                    brand = ?,
                    model = ?,
                    year = ?,
                    price = ?,
                    color = ?,
                    available = ?,
                    number_of_passenger = ?,
                    transmission_type = ?,
                    fuel_type = ?,
                    bike_type = ?,
                    has_gears = ?,
                    number_of_gears = ?,
                    engine_capacity = ?,
                    image_path = ?
                WHERE vehicle_id = ?
                  AND available = TRUE
                  AND NOT EXISTS (
                      SELECT 1 FROM sales
                      WHERE sales.vehicle_id = vehicles.vehicle_id
                  )
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            fillVehicleParameters(statement, vehicle);
            statement.setInt(16, vehicle.getVehicleId());

            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteVehicle(int vehicleId) throws SQLException {
        String sql = """
                DELETE FROM vehicles
                WHERE vehicle_id = ?
                  AND available = TRUE
                  AND NOT EXISTS (
                      SELECT 1 FROM sales
                      WHERE sales.vehicle_id = vehicles.vehicle_id
                  )
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, vehicleId);

            return statement.executeUpdate() == 1;
        }
    }

    private void fillVehicleParameters(PreparedStatement statement, Vehicle vehicle) throws SQLException {

        statement.setString(1, vehicle.getVehicleType());
        statement.setString(2, vehicle.getBrand());
        statement.setString(3, vehicle.getModel());
        statement.setInt(4, vehicle.getYear());
        statement.setBigDecimal(5, vehicle.getPrice());
        statement.setString(6, vehicle.getColor());
        statement.setBoolean(7, vehicle.isAvailable());

        // Default: subtype fields are NULL.
        statement.setNull(8, Types.INTEGER);
        statement.setNull(9, Types.VARCHAR);
        statement.setNull(10, Types.VARCHAR);
        statement.setNull(11, Types.VARCHAR);
        statement.setNull(12, Types.BOOLEAN);
        statement.setNull(13, Types.INTEGER);
        statement.setNull(14, Types.INTEGER);

        // 15 = optional photo file name
        if (vehicle.getImagePath() == null) {
            statement.setNull(15, Types.VARCHAR);
        } else {
            statement.setString(15, vehicle.getImagePath());
        }

        if (vehicle instanceof Car car) {

            statement.setInt(8, car.getNumberOfPassenger());
            statement.setString(9, car.getTransmissionType());
            statement.setString(10, car.getFuelType());

        } else if (vehicle instanceof Bike bike) {

            statement.setString(11, bike.getBikeType());
            statement.setBoolean(12, bike.hasGears());
            statement.setInt(13, bike.getNumberOfGears());

        } else if (vehicle instanceof Motorbike motorbike) {

            statement.setString(9, motorbike.getTransmissionType());
            statement.setInt(14, motorbike.getEngineCapacity());

        } else {
            throw new IllegalArgumentException("Unsupported vehicle type");
        }
    }

    /**
     * Converts one database row into the correct Vehicle subclass.
     */
    private Vehicle mapVehicle(ResultSet rs) throws SQLException {

        int id = rs.getInt("vehicle_id");
        String brand = rs.getString("brand");
        String model = rs.getString("model");
        int year = rs.getInt("year");
        java.math.BigDecimal price = rs.getBigDecimal("price");
        String color = rs.getString("color");
        boolean available = rs.getBoolean("available");

        String type = rs.getString("vehicle_type");

        Vehicle vehicle = switch (type) {

            case "CAR" -> new Car(
                    id, brand, model, year, price, color, available,
                    rs.getInt("number_of_passenger"),
                    rs.getString("transmission_type"),
                    rs.getString("fuel_type")
            );

            case "BIKE" -> new Bike(
                    id, brand, model, year, price, color, available,
                    rs.getString("bike_type"),
                    rs.getBoolean("has_gears"),
                    rs.getInt("number_of_gears")
            );

            case "MOTORBIKE" -> new Motorbike(
                    id, brand, model, year, price, color, available,
                    rs.getInt("engine_capacity"),
                    rs.getString("transmission_type")
            );

            default -> throw new SQLException(
                    "Unknown vehicle type: " + type
            );
        };
        vehicle.setImagePath(rs.getString("image_path"));
        return vehicle;
    }
}
