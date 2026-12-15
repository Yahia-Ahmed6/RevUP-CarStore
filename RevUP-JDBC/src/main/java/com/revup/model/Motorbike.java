package com.revup.model;
import java.math.BigDecimal;


public class Motorbike extends Vehicle {
    private int engineCapacity;
    private String transmissionType;

    public Motorbike(int vehicleId, String brand, String model, int year, BigDecimal price, String color, boolean available, int engineCapacity, String transmissionType) {

        super(vehicleId, brand, model, year, price, color, available);

        setEngineCapacity(engineCapacity);
        setTransmissionType(transmissionType);
    }

    public int getEngineCapacity() {return engineCapacity;}

    public void setEngineCapacity(int engineCapacity) {
        if (engineCapacity <= 0) {
            throw new IllegalArgumentException("Engine capacity must be greater than zero");
        }
        this.engineCapacity = engineCapacity;
    }

    public String getTransmissionType() {
        return transmissionType;
    }

    public void setTransmissionType(String transmissionType) {
        if (transmissionType == null || transmissionType.isBlank()) {
            throw new IllegalArgumentException("Transmission type is required");
        }
        if (!transmissionType.equalsIgnoreCase("Manual")
                && !transmissionType.equalsIgnoreCase("Automatic")
                && !transmissionType.equalsIgnoreCase("CVT")) {
            throw new IllegalArgumentException("Invalid transmission type");
        }
        this.transmissionType = transmissionType.trim();
    }
    @Override
    public String getVehicleType() {return "MOTORBIKE";}

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + " | Engine Capacity: " + engineCapacity + " cc"
                + " | Transmission: " + transmissionType;
    }
}
