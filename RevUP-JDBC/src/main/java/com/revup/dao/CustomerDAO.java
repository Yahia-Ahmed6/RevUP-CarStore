package com.revup.dao;

import com.revup.config.DBConnection;
import com.revup.model.Customer;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY customer_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                customers.add(mapCustomer(rs));
            }
        }

        return customers;
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    public void addCustomer(Customer customer) throws SQLException {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        String sql = """
                INSERT INTO customers (
                    name, phone, email,
                    total_purchases, category
                )
                VALUES (?, ?, ?, ?, ?)
                RETURNING customer_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.setBigDecimal(4, customer.getTotalPurchases());
            statement.setString(5, customer.getCategory().name());

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    customer.setCustomerId(rs.getInt("customer_id"));
                }
            }
        }
    }

    public boolean updateCustomer(Customer customer) throws SQLException {

        if (customer == null || customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer");
        }

        String sql = """
                UPDATE customers
                SET name = ?,
                    phone = ?,
                    email = ?
                WHERE customer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.setInt(4, customer.getCustomerId());

            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteCustomer(int customerId) throws SQLException {

        String sql = """
                DELETE FROM customers
                WHERE customer_id = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM sales
                      WHERE sales.customer_id = customers.customer_id
                  )
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() == 1;
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {

        BigDecimal totalPurchases =
                rs.getBigDecimal("total_purchases");

        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email"),
                totalPurchases
        );
    }
}
