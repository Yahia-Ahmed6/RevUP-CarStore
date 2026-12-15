package com.revup.dao;

import com.revup.config.DBConnection;
import com.revup.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }

        return users;
    }

    public User getUserById(int userId) throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    public User getUserByUsername(String username)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    public void addUser(User user) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        requireBcryptHash(user.getPasswordHash());

        String sql = """
                INSERT INTO users (
                    username, password_hash, full_name, role
                )
                VALUES (?, ?, ?, ?)
                RETURNING user_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getFullName());
            statement.setString(4, user.getRole());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    user.setUserId(rs.getInt("user_id"));
                }
            }
        }
    }

    public boolean updateUser(User user) throws SQLException {

        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user");
        }

        requireBcryptHash(user.getPasswordHash());

        String sql = """
                UPDATE users
                SET full_name = ?,
                    password_hash = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getPasswordHash());
            statement.setInt(3, user.getUserId());

            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteUser(int userId) throws SQLException {

        String sql = """
                DELETE FROM users
                WHERE user_id = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM sales
                      WHERE sales.user_id = users.user_id
                  )
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() == 1;
        }
    }

    private void requireBcryptHash(String hash) {
        if (hash == null || !hash.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")) {
            throw new IllegalArgumentException("Password must be a BCrypt hash");
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {

        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        String fullName = rs.getString("full_name");
        String role = rs.getString("role");

        return switch (role) {

            case "MANAGER" -> new Manager(
                    id, username, passwordHash, fullName
            );

            case "SALES_EMPLOYEE" -> new SalesEmployee(
                    id, username, passwordHash, fullName
            );

            default -> throw new SQLException(
                    "Unknown user role: " + role
            );
        };
    }
}
