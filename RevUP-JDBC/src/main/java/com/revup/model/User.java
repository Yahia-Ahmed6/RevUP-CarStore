package com.revup.model;

public abstract class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;

    public User(int userId, String username, String passwordHash, String fullName) {
        setUserId(userId);
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
    }

    public int getUserId() {
        return userId;
    }
    public void setUserId(int userId) {
        if (userId < 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        if (username == null || username.trim().length() <= 3) {
            throw new IllegalArgumentException(
                    "Username must be more than 3 characters."
            );
        }
        this.username = username.trim();
    }


    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() <= 3) {
            throw new IllegalArgumentException(
                    "Full name must be more than 3 characters."
            );
        }
        this.fullName = fullName.trim();
    }

    public abstract String getRole();

    public String displayDetails() {
        return "User ID: " + userId
                + " | Username: " + username
                + " | Full Name: " + fullName
                + " | Role: " + getRole();
    }
}