package com.revup.dao;

import com.revup.config.DBConnection;
import com.revup.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final UserDAO userDAO = new UserDAO();

    public void addSale(Connection connection, Sale sale)
            throws SQLException {
        if (connection == null || sale == null) {
            throw new IllegalArgumentException(
                    "Connection and sale cannot be null"
            );
        }

        String sql = """
                INSERT INTO sales (
                    customer_id,
                    vehicle_id,
                    user_id,
                    sale_date,
                    original_price,
                    discount_amount,
                    final_price
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING sale_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sale.getCustomer().getCustomerId());
            statement.setInt(2, sale.getVehicle().getVehicleId());
            statement.setInt(3, sale.getEmployee().getUserId());
            statement.setDate(
                    4,
                    Date.valueOf(sale.getSaleDate())
            );
            statement.setBigDecimal(5, sale.getOriginalPrice());
            statement.setBigDecimal(6, sale.getDiscountAmount());
            statement.setBigDecimal(7, sale.getFinalPrice());

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    sale.setSaleId(rs.getInt("sale_id"));
                }
            }
        }
    }
    public List<Sale> getAllSales() throws SQLException {

        List<Sale> sales = new ArrayList<>();

        String sql = "SELECT * FROM sales ORDER BY sale_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                sales.add(mapSale(rs));
            }
        }

        return sales;
    }

    public Sale getSaleById(int saleId) throws SQLException {

        String sql = "SELECT * FROM sales WHERE sale_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, saleId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapSale(rs);
                }
            }
        }

        return null;
    }

    private Sale mapSale(ResultSet rs) throws SQLException {

        int customerId = rs.getInt("customer_id");
        int vehicleId = rs.getInt("vehicle_id");
        int userId = rs.getInt("user_id");

        Customer customer =
                customerDAO.getCustomerById(customerId);

        Vehicle vehicle =
                vehicleDAO.getVehicleById(vehicleId);

        User user =
                userDAO.getUserById(userId);

        if (customer == null || vehicle == null) {
            throw new SQLException(
                    "Sale references missing customer or vehicle"
            );
        }

        if (!(user instanceof SalesEmployee employee)) {
            throw new SQLException(
                    "Sale must belong to a SalesEmployee"
            );
        }

        return new Sale(
                rs.getInt("sale_id"),
                customer,
                vehicle,
                employee,
                rs.getDate("sale_date").toLocalDate(),
                rs.getBigDecimal("original_price"),
                rs.getBigDecimal("discount_amount"),
                rs.getBigDecimal("final_price")
        );
    }
}
