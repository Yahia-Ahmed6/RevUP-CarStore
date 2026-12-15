package com.revup.model;
import java.math.BigDecimal;

public class Car extends Vehicle {
    private int numberOfPassenger;
    private String transmissionType;
    private String fuelType;

    public Car(int vehicleId, String brand, String model, int year, BigDecimal price, String color, boolean available, int numberOfPassenger, String transmissionType, String fuelType) {

        super(vehicleId, brand, model, year, price, color, available);

        setNumberOfPassenger(numberOfPassenger);
        setTransmissionType(transmissionType);
        setFuelType(fuelType);
    }

    public int getNumberOfPassenger() {
        return numberOfPassenger;
    }
    public void setNumberOfPassenger(int numberOfPassenger) {
        if (numberOfPassenger < 2 ||numberOfPassenger >8) {
            throw new IllegalArgumentException(
                    "Number of passengers must be greater than 1 and  less than 9"
            );
        }
        this.numberOfPassenger = numberOfPassenger;
    }

    public String getTransmissionType() {
        return transmissionType;
    }
    public void setTransmissionType(String transmissionType) {
        if (transmissionType == null  || transmissionType.isBlank()) {
            throw new IllegalArgumentException(
                    "Transmission type is required"
            );
        }
        if(!transmissionType.equalsIgnoreCase("Automatic")
                && !transmissionType.equalsIgnoreCase("Manual")
                && !transmissionType.equalsIgnoreCase("Electric")) {
            throw new IllegalArgumentException("Invalid transmission type");
        }
        this.transmissionType = transmissionType.trim();
    }

    public String getFuelType() {
        return fuelType;
    }
    public void setFuelType(String fuelType) {
        if (fuelType == null || fuelType.isBlank()) {
            throw new IllegalArgumentException(
                    "Fuel type is required"
            );
        }
        if (!fuelType.equalsIgnoreCase("Petrol")
                && !fuelType.equalsIgnoreCase("Diesel")
                && !fuelType.equalsIgnoreCase("Gas")
                && !fuelType.equalsIgnoreCase("Electric")) {
            throw new IllegalArgumentException("Invalid fuel type");

        }
        this.fuelType = fuelType.trim();
    }

    @Override
    public String getVehicleType() {return "CAR";}

    @Override
    public String displayDetails(){
        return super.displayDetails()
                + " | Passengers: " + numberOfPassenger
                + " | Transmission: " + transmissionType
                + " | Fuel: " + fuelType;
    }
}
