package com.revup.gui.util;

import com.revup.model.Bike;
import com.revup.model.Car;
import com.revup.model.Motorbike;
import com.revup.model.Vehicle;

/** Text descriptions of vehicles for tables and dialogs. */
public final class VehicleInfo {

    private VehicleInfo() {}

    public static String name(Vehicle v) {
        return v.getBrand() + " " + v.getModel() + " (" + v.getYear() + ")";
    }

    public static String status(Vehicle v) {
        return v.isAvailable() ? "Available" : "Sold";
    }

    public static String describe(Vehicle v) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(v.getVehicleId()).append("\n");
        sb.append("Type: ").append(v.getVehicleType()).append("\n");
        sb.append("Brand: ").append(v.getBrand()).append("\n");
        sb.append("Model: ").append(v.getModel()).append("\n");
        sb.append("Year: ").append(v.getYear()).append("\n");
        sb.append("Price: ").append(Fmt.money(v.getPrice())).append("\n");
        sb.append("Color: ").append(v.getColor()).append("\n");
        sb.append("Status: ").append(status(v)).append("\n");

        if (v instanceof Car car) {
            sb.append("Passengers: ").append(car.getNumberOfPassenger()).append("\n");
            sb.append("Transmission: ").append(car.getTransmissionType()).append("\n");
            sb.append("Fuel: ").append(car.getFuelType()).append("\n");
        } else if (v instanceof Bike bike) {
            sb.append("Bike type: ").append(bike.getBikeType()).append("\n");
            sb.append("Has gears: ").append(bike.hasGears() ? "Yes" : "No").append("\n");
            sb.append("Number of gears: ").append(bike.getNumberOfGears()).append("\n");
        } else if (v instanceof Motorbike moto) {
            sb.append("Engine capacity: ").append(moto.getEngineCapacity()).append(" cc\n");
            sb.append("Transmission: ").append(moto.getTransmissionType()).append("\n");
        }
        return sb.toString();
    }
}
