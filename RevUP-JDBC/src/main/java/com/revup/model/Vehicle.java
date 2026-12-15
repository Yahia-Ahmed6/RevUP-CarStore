package com.revup.model;
import java.math.BigDecimal;

public abstract class Vehicle {
    private int vehicleId;
    private String brand;
    private String model;
    private int year;
    private BigDecimal price;
    private String color;
    private boolean available;
    private String imagePath;   // file name of the vehicle photo (optional, may be null)

    public Vehicle(int vehicleId, String brand, String model, int year, BigDecimal price, String color, boolean available) {
        setVehicleId(vehicleId);
        setBrand(brand);
        setModel(model);
        setYear(year);
        setPrice(price);
        setColor(color);
        setAvailable(available);
    }

    public int getVehicleId() {return vehicleId;}

    public void setVehicleId(int vehicleId) {
        if (vehicleId < 0) {
            throw new IllegalArgumentException("Invalid vehicle ID");
        }
        this.vehicleId = vehicleId;
    }

    public String getBrand() {
        return brand;
    }
    public void setBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand is required");
        }
        this.brand = brand.trim();
    }

    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Model is required");
        }
        this.model = model.trim();
    }

    public int getYear() {
        return year;
    }
    public void setYear(int year) {
        if (year < 1985 || year > 2027) {
            throw new IllegalArgumentException("Invalid vehicle year");
        }
        this.year = year;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0 || price.scale() > 2 ) {
            throw new IllegalArgumentException("Invalid vehicle price");
        }
        this.price = price;
    }

    public String getColor() {
        return color;
    }
    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid vehicle color");
        }
        this.color = color.trim();
    }

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getImagePath() {
        return imagePath;
    }
    public void setImagePath(String imagePath) {
        this.imagePath = (imagePath == null || imagePath.isBlank()) ? null : imagePath.trim();
    }

    public abstract String getVehicleType();

    public String displayDetails() {
        return "ID: " + vehicleId
                + " | Type: " + getVehicleType()
                + " | Brand: " + brand
                + " | Model: " + model
                + " | Year: " + year
                + " | Price: " + price
                + " | Color: " + color
                + " | Available: " + available;
    }
}
