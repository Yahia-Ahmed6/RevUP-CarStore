package com.revup.model;

public class SalesEmployee extends User {
    public SalesEmployee(int userId, String username, String passwordHash, String fullName) {
        super(userId, username, passwordHash, fullName);
    }
    @Override
    public String getRole() {
        return "SALES_EMPLOYEE";
    }
}
