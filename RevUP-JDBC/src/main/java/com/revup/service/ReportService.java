
package com.revup.service;

import com.revup.config.DBConnection;
import com.revup.model.Manager;
import com.revup.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private void checkManager(User user) {
        if (!(user instanceof Manager)) {
            throw new SecurityException(
                    "Access denied: Manager only"
            );
        }
    }

    /**
     * Report 1: Inventory summary.
     */
    public void inventoryReport(User user) throws SQLException {

        checkManager(user);

        String sql = """
                SELECT
                    vehicle_type,
                    COUNT(*) AS total,
                    COUNT(*) FILTER (WHERE available = TRUE)
                        AS available_count,
                    COUNT(*) FILTER (WHERE available = FALSE)
                        AS sold_count,
                    COALESCE(
                        SUM(price) FILTER (WHERE available = TRUE),
                        0
                    ) AS available_value
                FROM vehicles
                GROUP BY vehicle_type
                ORDER BY vehicle_type
                """;

        System.out.println("\n=== INVENTORY REPORT ===");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                        "Type: " + rs.getString("vehicle_type")
                                + " | Total: " + rs.getInt("total")
                                + " | Available: "
                                + rs.getInt("available_count")
                                + " | Sold: " + rs.getInt("sold_count")
                                + " | Available Value: "
                                + rs.getBigDecimal("available_value")
                );
            }
        }
    }

    /**
     * Report 2: Detailed sales history.
     */
    public void salesReport(User user) throws SQLException {

        checkManager(user);

        String sql = """
                SELECT
                    s.sale_id,
                    s.sale_date,
                    c.name AS customer_name,
                    v.brand,
                    v.model,
                    u.full_name AS employee_name,
                    s.original_price,
                    s.discount_amount,
                    s.final_price
                FROM sales s
                JOIN customers c
                    ON s.customer_id = c.customer_id
                JOIN vehicles v
                    ON s.vehicle_id = v.vehicle_id
                JOIN users u
                    ON s.user_id = u.user_id
                ORDER BY s.sale_date DESC, s.sale_id DESC
                """;

        System.out.println("\n=== SALES REPORT ===");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                        "Sale ID: " + rs.getInt("sale_id")
                                + " | Date: " + rs.getDate("sale_date")
                                + " | Customer: "
                                + rs.getString("customer_name")
                                + " | Vehicle: "
                                + rs.getString("brand") + " "
                                + rs.getString("model")
                                + " | Employee: "
                                + rs.getString("employee_name")
                                + " | Original: "
                                + rs.getBigDecimal("original_price")
                                + " | Discount: "
                                + rs.getBigDecimal("discount_amount")
                                + " | Final: "
                                + rs.getBigDecimal("final_price")
                );
            }
        }
    }

    /**
     * Report 3: Revenue summary.
     */
    public void revenueReport(User user) throws SQLException {

        checkManager(user);

        String sql = """
                SELECT
                    COUNT(*) AS total_sales,
                    COALESCE(SUM(original_price), 0)
                        AS gross_revenue,
                    COALESCE(SUM(discount_amount), 0)
                        AS total_discounts,
                    COALESCE(SUM(final_price), 0)
                        AS net_revenue
                FROM sales
                """;

        System.out.println("\n=== REVENUE REPORT ===");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {

                System.out.println(
                        "Total Sales: " + rs.getInt("total_sales")
                );

                System.out.println(
                        "Gross Revenue: "
                                + rs.getBigDecimal("gross_revenue")
                );

                System.out.println(
                        "Total Discounts: "
                                + rs.getBigDecimal("total_discounts")
                );

                System.out.println(
                        "Net Revenue: "
                                + rs.getBigDecimal("net_revenue")
                );
            }
        }
    }

    /**
     * Report 4: Top 5 customers by recorded sales.
     */
    public void topCustomersReport(User user)
            throws SQLException {

        checkManager(user);

        String sql = """
                SELECT
                    c.customer_id,
                    c.name,
                    c.category,
                    COUNT(s.sale_id) AS number_of_sales,
                    COALESCE(SUM(s.final_price), 0)
                        AS total_spent
                FROM customers c
                JOIN sales s
                    ON c.customer_id = s.customer_id
                GROUP BY
                    c.customer_id, c.name, c.category
                ORDER BY total_spent DESC
                LIMIT 5
                """;

        System.out.println("\n=== TOP CUSTOMERS REPORT ===");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                        "Customer: " + rs.getString("name")
                                + " | Category: "
                                + rs.getString("category")
                                + " | Sales: "
                                + rs.getInt("number_of_sales")
                                + " | Total Spent: "
                                + rs.getBigDecimal("total_spent")
                );
            }
        }
    }

    // ================================================================
    // GUI SUPPORT (added for the JavaFX GUI).
    // The four methods above print to the console and return nothing.
    // The methods below run the SAME queries but RETURN the rows, so the
    // GUI can show them in tables. Each row is a Map: column name -> value.
    // The original console methods are unchanged.
    // ================================================================

    private List<Map<String, Object>> readRows(String sql, String... columns)
            throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                // columns = pairs: {"Header", "sql_column", "Header", "sql_column", ...}
                for (int i = 0; i < columns.length; i += 2) {
                    row.put(columns[i], rs.getObject(columns[i + 1]));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    public List<Map<String, Object>> inventoryData(User user) throws SQLException {
        checkManager(user);
        String sql = """
                SELECT
                    vehicle_type,
                    COUNT(*) AS total,
                    COUNT(*) FILTER (WHERE available = TRUE) AS available_count,
                    COUNT(*) FILTER (WHERE available = FALSE) AS sold_count,
                    COALESCE(SUM(price) FILTER (WHERE available = TRUE), 0) AS available_value
                FROM vehicles
                GROUP BY vehicle_type
                ORDER BY vehicle_type
                """;
        return readRows(sql,
                "Vehicle Type", "vehicle_type",
                "Total", "total",
                "Available", "available_count",
                "Sold", "sold_count",
                "Available Value", "available_value");
    }

    public List<Map<String, Object>> salesData(User user) throws SQLException {
        checkManager(user);
        String sql = """
                SELECT
                    s.sale_id,
                    s.sale_date,
                    c.name AS customer_name,
                    v.brand || ' ' || v.model AS vehicle_name,
                    u.full_name AS employee_name,
                    s.original_price,
                    s.discount_amount,
                    s.final_price
                FROM sales s
                JOIN customers c ON s.customer_id = c.customer_id
                JOIN vehicles v ON s.vehicle_id = v.vehicle_id
                JOIN users u ON s.user_id = u.user_id
                ORDER BY s.sale_date DESC, s.sale_id DESC
                """;
        return readRows(sql,
                "Sale ID", "sale_id",
                "Date", "sale_date",
                "Customer", "customer_name",
                "Vehicle", "vehicle_name",
                "Employee", "employee_name",
                "Original Price", "original_price",
                "Discount", "discount_amount",
                "Final Price", "final_price");
    }

    public List<Map<String, Object>> revenueData(User user) throws SQLException {
        checkManager(user);
        String sql = """
                SELECT
                    COUNT(*) AS total_sales,
                    COALESCE(SUM(original_price), 0) AS gross_revenue,
                    COALESCE(SUM(discount_amount), 0) AS total_discounts,
                    COALESCE(SUM(final_price), 0) AS net_revenue
                FROM sales
                """;
        return readRows(sql,
                "Total Sales", "total_sales",
                "Gross Revenue", "gross_revenue",
                "Total Discounts", "total_discounts",
                "Net Revenue", "net_revenue");
    }

    public List<Map<String, Object>> topCustomersData(User user) throws SQLException {
        checkManager(user);
        String sql = """
                SELECT
                    c.customer_id,
                    c.name,
                    c.category,
                    COUNT(s.sale_id) AS number_of_sales,
                    COALESCE(SUM(s.final_price), 0) AS total_spent
                FROM customers c
                JOIN sales s ON c.customer_id = s.customer_id
                GROUP BY c.customer_id, c.name, c.category
                ORDER BY total_spent DESC
                LIMIT 5
                """;
        return readRows(sql,
                "Customer ID", "customer_id",
                "Name", "name",
                "Category", "category",
                "Sales", "number_of_sales",
                "Total Spent", "total_spent");
    }
}
