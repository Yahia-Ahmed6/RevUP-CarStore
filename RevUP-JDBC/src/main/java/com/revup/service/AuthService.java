package com.revup.service;

import com.revup.dao.UserDAO;
import com.revup.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User registerByManager(
            String managerUsername,
            String managerPassword,
            User newUser,
            String newUserPassword
    ) throws SQLException {

        User manager = login(managerUsername, managerPassword);

        if (!isManager(manager)) {
            throw new SecurityException(
                    "Manager authentication required"
            );
        }

        return register(newUser, newUserPassword);
    }

    // Internal registration logic
    private User register(User user, String password)
            throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        if (password == null
                || password.length() < 8
                || password.length() > 72) {
            throw new IllegalArgumentException(
                    "Password must contain 8 to 72 characters"
            );
        }

        if (userDAO.getUserByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        user.setPasswordHash(passwordHash);

        try {
            userDAO.addUser(user);

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Username already exists", e
                );
            }

            throw e;
        }

        return user;
    }

    // Login using username and password
    public User login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null) {
            return null;
        }

        User user = userDAO.getUserByUsername(username.trim());

        if (user == null) {
            return null;
        }

        try {
            if (BCrypt.checkpw(password, user.getPasswordHash())) {
                return user;
            }

        } catch (IllegalArgumentException e) {
            return null;
        }

        return null;
    }

    public boolean isManager(User user) {
        return user != null && "MANAGER".equals(user.getRole());
    }

    public boolean isSalesEmployee(User user) {
        return user != null && "SALES_EMPLOYEE".equals(user.getRole());
    }
}
