package com.revup.model;

public class Manager extends User {
    public Manager(int userId, String username,String passwordHash, String fullName) {
        super(userId, username, passwordHash, fullName);
    }
    @Override
    public String getRole() {
        return "MANAGER";
    }
}
