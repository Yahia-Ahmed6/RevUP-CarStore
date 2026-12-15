package com.revup.service;

import com.revup.config.DBConnection;
import com.revup.dao.SaleDAO;
import com.revup.model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class CarStore {
    private final SaleDAO saleDAO = new SaleDAO();

    public Sale makeSale(int customerId, int vehicleId,int employeeId) throws SQLException {

        if (customerId <= 0 || vehicleId <= 0 || employeeId <= 0) {
            throw new SQLException("Customer, vehicle and employee IDs must be positive");
        }
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Customer customer = loadCustomer(connection, customerId);

                if (customer == null) {
                    throw new SQLException("Customer not found");
                }

                // 2. Lock vehicle row.
                Vehicle vehicle = loadVehicle(connection, vehicleId);

                if (vehicle == null) {
                    throw new SQLException("Vehicle not found");
                }

                if (!vehicle.isAvailable()) {
                    throw new SQLException("Vehicle is already sold");
                }

                SalesEmployee employee = loadEmployee(connection, employeeId);

                if (employee == null) {
                    throw new SQLException(
                            "Sales employee not found or invalid role"
                    );
                }

                // 4. Calculate sale prices.
                Sale sale = new Sale(
                        0,
                        customer,
                        vehicle,
                        employee,
                        LocalDate.now()
                );

                // 5. Mark vehicle as sold.
                String updateVehicleSql = """
                        UPDATE vehicles
                        SET available = FALSE
                        WHERE vehicle_id = ?
                          AND available = TRUE
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateVehicleSql)) {

                    statement.setInt(1, vehicleId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Vehicle could not be marked as sold"
                        );
                    }
                }

                // 6. Insert sale.
                saleDAO.addSale(connection, sale);

                // 7. Update customer purchases and category.
                BigDecimal newTotal = customer.getTotalPurchases()
                        .add(sale.getFinalPrice());

                CustomerCategory newCategory =
                        CustomerCategory.fromTotalPurchases(newTotal);

                String updateCustomerSql = """
                        UPDATE customers
                        SET total_purchases = ?,
                            category = ?
                        WHERE customer_id = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateCustomerSql)) {

                    statement.setBigDecimal(1, newTotal);
                    statement.setString(2, newCategory.name());
                    statement.setInt(3, customerId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Customer could not be updated"
                        );
                    }
                }

                // 8. Save all changes together.
                connection.commit();

                vehicle.setAvailable(false);
                customer.addPurchase(sale.getFinalPrice());

                return sale;

            } catch (Exception e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Sale transaction failed", e
                );
            }
        }
    }

    /**
     * Reads and locks a customer for the transaction.
     */
    private Customer loadCustomer(Connection connection, int id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM customers
                WHERE customer_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getBigDecimal("total_purchases")
                );
            }
        }
    }

    /**
     * Reads and locks a vehicle.
     * Uses VehicleDAO-style mapping for subclasses.
     */
    private Vehicle loadVehicle(Connection connection, int id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM vehicles
                WHERE vehicle_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                int vehicleId = rs.getInt("vehicle_id");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                int year = rs.getInt("year");
                BigDecimal price = rs.getBigDecimal("price");
                String color = rs.getString("color");
                boolean available = rs.getBoolean("available");

                return switch (rs.getString("vehicle_type")) {

                    case "CAR" -> new Car(
                            vehicleId, brand, model, year,
                            price, color, available,
                            rs.getInt("number_of_passenger"),
                            rs.getString("transmission_type"),
                            rs.getString("fuel_type")
                    );

                    case "BIKE" -> new Bike(
                            vehicleId, brand, model, year,
                            price, color, available,
                            rs.getString("bike_type"),
                            rs.getBoolean("has_gears"),
                            rs.getInt("number_of_gears")
                    );

                    case "MOTORBIKE" -> new Motorbike(
                            vehicleId, brand, model, year,
                            price, color, available,
                            rs.getInt("engine_capacity"),
                            rs.getString("transmission_type")
                    );

                    default -> throw new SQLException(
                            "Unknown vehicle type"
                    );
                };
            }
        }
    }

    /**
     * Loads a user only if their role is SALES_EMPLOYEE.
     */
    private SalesEmployee loadEmployee(Connection connection, int id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM users
                WHERE user_id = ?
                  AND role = 'SALES_EMPLOYEE'
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new SalesEmployee(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("full_name")
                );
            }
        }
    }
}
