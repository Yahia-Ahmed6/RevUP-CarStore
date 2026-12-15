package com.revup.model;
import java.math.BigDecimal;

public class Bike extends Vehicle {
    private String bikeType;
    private boolean hasGears;
    private int numberOfGears;

    public Bike(int vehicleId, String brand, String model, int year, BigDecimal price, String color, boolean available, String bikeType, boolean hasGears, int numberOfGears) {

        super(vehicleId, brand, model, year, price, color, available);

        setBikeType(bikeType);
        setGears(hasGears, numberOfGears);
    }

    public String getBikeType() {
        return bikeType;
    }
    public void setBikeType(String bikeType) {
        if (bikeType == null || bikeType.isBlank()) {
            throw new IllegalArgumentException("Bike type is required");
        }
        this.bikeType = bikeType.trim();
    }

    public boolean hasGears() {
        return hasGears;
    }

    public int getNumberOfGears() {
        return numberOfGears;
    }
    public void setGears(boolean hasGears, int numberOfGears) {
        if (numberOfGears < 0) {
            throw new IllegalArgumentException(
                    "Number of gears cannot be negative"
            );
        }
        if (!hasGears && numberOfGears != 0) {
            throw new IllegalArgumentException(
                    "Bike without gears must have zero gears"
            );
        }
        if (hasGears && numberOfGears <= 0) {
            throw new IllegalArgumentException(
                    "Bike with gears must have at least one gear"
            );
        }
        this.hasGears = hasGears;
        this.numberOfGears = numberOfGears;
    }

    @Override
    public String getVehicleType() {return "BIKE";}

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + " | Bike Type: " + bikeType
                + " | Has Gears: " + hasGears
                + " | Number of Gears: " + numberOfGears;
    }
}
