package com.revup.model;
import java.math.BigDecimal;

public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private BigDecimal totalPurchases;
    private CustomerCategory category;

    public Customer(int customerId, String name, String phone, String email, BigDecimal totalPurchases) {

        setCustomerId(customerId);
        setName(name);
        setPhone(phone);
        setEmail(email);
        setTotalPurchases(totalPurchases);
    }

    public int getCustomerId() {
        return customerId;
    }
    public void setCustomerId(int customerId) {
        if (customerId < 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }

        String trimmedName = name.trim();
        if (trimmedName.length() == 1 || trimmedName.length() == 2) {
            throw new IllegalArgumentException("Customer name must be at least 3 characters long");
        }
        this.name = trimmedName;
    }

    public String getPhone() {return phone;}

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        else {
            String trimmedPhone = phone.trim();
            if (trimmedPhone.length() == 11 && trimmedPhone.matches("[0-9]+")){
                this.phone = trimmedPhone;
            } else {
                throw new IllegalArgumentException("Phone number must consist of exactly 11 digits");
            }
        }
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        email = email.trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        this.email = email;
    }

    public BigDecimal getTotalPurchases() {
        return totalPurchases;
    }

    private void setTotalPurchases(BigDecimal totalPurchases) {
        if (totalPurchases == null || totalPurchases.signum() < 0) {
            throw new IllegalArgumentException(
                    "Total purchases cannot be negative or null"
            );
        }
        this.totalPurchases = totalPurchases;
        updateCategory();
    }

    public CustomerCategory getCategory() {
        return category;
    }

    public void addPurchase(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid purchase amount"
            );
        }
        setTotalPurchases(totalPurchases.add(amount));
    }

    public void updateCategory() {
        category = CustomerCategory.fromTotalPurchases(totalPurchases);
    }

    public BigDecimal getDiscountRate() {
        return category.getDiscountRate();
    }

    public String displayDetails() {
        return "Customer ID: " + customerId
                + " | Name: " + name
                + " | Phone: " + phone
                + " | Email: " + email
                + " | Total Purchases: " + totalPurchases
                + " | Category: " + category
                + " | Discount Rate: " + getDiscountRate();
    }
}
