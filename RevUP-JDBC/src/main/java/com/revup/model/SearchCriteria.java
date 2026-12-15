package com.revup.model;

import java.math.BigDecimal;

public class SearchCriteria {
    private String brand;
    private String model;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minYear;
    private Integer maxYear;
    private String color;
    private String vehicleType;
    private Boolean available;

    public String getBrand() {
        return brand;
    }
    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        if (minPrice != null && (minPrice.signum() < 0 || (maxPrice != null && minPrice.compareTo(maxPrice) > 0)))
            throw new IllegalArgumentException("Invalid minimum price");
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        if (maxPrice != null && (maxPrice.signum() < 0 || (minPrice != null && maxPrice.compareTo(minPrice) < 0)))
            throw new IllegalArgumentException("Invalid maximum price");
        this.maxPrice = maxPrice;
    }

    public Integer getMinYear() {
        return minYear;
    }

    public void setMinYear(Integer minYear) {
        if (minYear != null && (minYear < 1985 || minYear > 2027 || (maxYear != null && minYear > maxYear)))
            throw new IllegalArgumentException("Invalid minimum year");
        this.minYear = minYear;
    }

    public Integer getMaxYear() {
        return maxYear;
    }

    public void setMaxYear(Integer maxYear) {
        if (maxYear != null && (maxYear < 1985 || maxYear > 2027 || (minYear != null && maxYear < minYear)))
            throw new IllegalArgumentException("Invalid maximum year");
        this.maxYear = maxYear;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public boolean matches(Vehicle vehicle) {
        if (vehicle == null) {
            return false;
        }

        if (brand != null && !brand.equalsIgnoreCase(vehicle.getBrand())) {
            return false;
        }

        if (model != null && !model.equalsIgnoreCase(vehicle.getModel())) {
            return false;
        }

        if (minPrice != null && vehicle.getPrice().compareTo(minPrice) < 0) {
            return false;
        }

        if (maxPrice != null && vehicle.getPrice().compareTo(maxPrice) > 0) {
            return false;
        }

        if (minYear != null && vehicle.getYear() < minYear) {
            return false;
        }

        if (maxYear != null && vehicle.getYear() > maxYear) {
            return false;
        }

        if (color != null && !color.equalsIgnoreCase(vehicle.getColor())) {
            return false;
        }

        if (vehicleType != null && !vehicleType.equalsIgnoreCase(vehicle.getVehicleType())) {
            return false;
        }

        if (available != null && vehicle.isAvailable() != available) {
            return false;
        }
        return true;
    }
}
