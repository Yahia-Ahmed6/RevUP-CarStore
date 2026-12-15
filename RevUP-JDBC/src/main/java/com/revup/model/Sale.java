package com.revup.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Sale {

    private int saleId;
    private Customer customer;
    private Vehicle vehicle;
    private SalesEmployee employee;
    private LocalDate saleDate;

    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;

    // Constructor 1: Create a new sale
    public Sale(int saleId, Customer customer, Vehicle vehicle, SalesEmployee employee, LocalDate saleDate) {

        setSaleId(saleId);
        setCustomer(customer);
        setVehicle(vehicle);
        setEmployee(employee);
        setSaleDate(saleDate);
        calculateDiscount();
        calculateFinalPrice();
    }

    // Constructor 2: Load an existing sale from the database
    public Sale(int saleId, Customer customer, Vehicle vehicle, SalesEmployee employee, LocalDate saleDate, BigDecimal originalPrice, BigDecimal discountAmount, BigDecimal finalPrice) {

        this(saleId, customer, vehicle, employee, saleDate);
        setSalePrices(originalPrice, discountAmount, finalPrice);
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        if (saleId < 0) {
            throw new IllegalArgumentException("Invalid sale ID");
        }
        this.saleId = saleId;
    }

    public Customer getCustomer() {
        return customer;
    }

    private void setCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        this.customer = customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    private void setVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle is required");
        }
        if (vehicle.getPrice() == null || vehicle.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Invalid vehicle price");
        }
        this.vehicle = vehicle;
    }

    public SalesEmployee getEmployee() {
        return employee;
    }

    private void setEmployee(SalesEmployee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee is required");
        }
        this.employee = employee;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    private void setSaleDate(LocalDate saleDate) {
        if (saleDate == null) {
            throw new IllegalArgumentException("Sale date is required");
        }
        this.saleDate = saleDate;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    private void setSalePrices(BigDecimal originalPrice, BigDecimal discountAmount, BigDecimal finalPrice) {

        if (originalPrice == null || discountAmount == null || finalPrice == null) {
            throw new IllegalArgumentException("Sale prices cannot be null");
        }

        if (originalPrice.signum() < 0
                || discountAmount.signum() < 0
                || discountAmount.compareTo(originalPrice) > 0
                || finalPrice.compareTo(originalPrice.subtract(discountAmount)) != 0) {

            throw new IllegalArgumentException("Invalid sale prices");
        }

        this.originalPrice = originalPrice;
        this.discountAmount = discountAmount;
        this.finalPrice = finalPrice;
    }

    public void calculateDiscount() {
        BigDecimal price = vehicle.getPrice();

        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid vehicle price");
        }

        BigDecimal original = price.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = original
                .multiply(customer.getDiscountRate())
                .setScale(2, RoundingMode.HALF_UP);

        setSalePrices(original, discount, original.subtract(discount));
    }

    public void calculateFinalPrice() {
        if (originalPrice == null || discountAmount == null) {
            throw new IllegalStateException("Sale prices are not calculated");
        }

        setSalePrices(
                originalPrice,
                discountAmount,
                originalPrice.subtract(discountAmount)
        );
    }

    public String displaySaleDetails() {
        return "Sale ID: " + saleId
                + " | Customer: " + customer.getName()
                + " | Vehicle: " + vehicle.getBrand()
                + " " + vehicle.getModel()
                + " | Employee: " + employee.getFullName()
                + " | Date: " + saleDate
                + " | Original Price: " + originalPrice
                + " | Discount: " + discountAmount
                + " | Final Price: " + finalPrice;
    }
}