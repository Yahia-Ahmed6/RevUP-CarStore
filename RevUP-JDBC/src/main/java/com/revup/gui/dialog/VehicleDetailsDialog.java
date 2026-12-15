package com.revup.gui.dialog;

import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleImages;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.Bike;
import com.revup.model.Car;
import com.revup.model.Motorbike;
import com.revup.model.Vehicle;
import javafx.scene.Node;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

/** Vehicle details popup: key-value specs in a clean 2-column grid. */
public class VehicleDetailsDialog {

    public static void show(Vehicle v) {
        ModalDialog modal = new ModalDialog("Vehicle Details", ModalDialog.Kind.FORM, 780);

        Label headline = new Label(VehicleInfo.name(v));
        headline.getStyleClass().add("modal-headline");

        List<Node> general = new ArrayList<>();
        general.add(ModalDialog.tile("Vehicle ID", String.valueOf(v.getVehicleId())));
        general.add(ModalDialog.tile("Class", v.getVehicleType()));
        general.add(ModalDialog.tile("Brand", v.getBrand()));
        general.add(ModalDialog.tile("Model", v.getModel()));
        general.add(ModalDialog.tile("Year", String.valueOf(v.getYear())));
        general.add(ModalDialog.tile("Color", v.getColor()));
        general.add(ModalDialog.tile("Price", Fmt.money(v.getPrice())));
        general.add(ModalDialog.tile("Status", VehicleInfo.status(v),
                v.isAvailable() ? "status-available" : "status-sold"));

        List<Node> specs = new ArrayList<>();
        if (v instanceof Car car) {
            specs.add(ModalDialog.tile("Passengers", String.valueOf(car.getNumberOfPassenger())));
            specs.add(ModalDialog.tile("Transmission", car.getTransmissionType()));
            specs.add(ModalDialog.tile("Fuel Type", car.getFuelType()));
        } else if (v instanceof Bike bike) {
            specs.add(ModalDialog.tile("Bike Type", bike.getBikeType()));
            specs.add(ModalDialog.tile("Has Gears", bike.hasGears() ? "Yes" : "No"));
            specs.add(ModalDialog.tile("Number of Gears", String.valueOf(bike.getNumberOfGears())));
        } else if (v instanceof Motorbike moto) {
            specs.add(ModalDialog.tile("Engine Capacity", moto.getEngineCapacity() + " cc"));
            specs.add(ModalDialog.tile("Transmission", moto.getTransmissionType()));
        }

        // photo (or a "No image" placeholder), centred under the headline
        StackPane photo = new StackPane(VehicleImages.box(v.getImagePath(), 712, 360));
        photo.setAlignment(Pos.CENTER);

        modal.getBody().getChildren().addAll(
                headline,
                photo,
                ModalDialog.sectionTitle("General"),
                ModalDialog.detailGrid(general.toArray(new Node[0])),
                ModalDialog.sectionTitle("Specifications"),
                ModalDialog.detailGrid(specs.toArray(new Node[0])));

        modal.addButton("Close", "modal-btn-primary", modal::close).setDefaultButton(true);
        modal.showAndWait();
    }
}
