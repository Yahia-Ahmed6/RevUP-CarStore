package com.revup.gui.dialog;

import com.revup.gui.util.VehicleImages;
import com.revup.model.Bike;
import com.revup.model.Car;
import com.revup.model.Motorbike;
import com.revup.model.Vehicle;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Add / Edit vehicle popup (custom modal).
 *  - Segmented toggle CAR | MOTORBIKE | BIKE chooses which row of fields is shown.
 *  - Validation is NOT repeated here: the form builds the model object and the model
 *    constructors/setters throw IllegalArgumentException, which is shown in a red banner.
 */
public class VehicleDialog {

    /** @param existing null = add a new vehicle, otherwise edit this one. */
    public static Optional<Vehicle> show(Vehicle existing) {
        boolean editing = existing != null;
        ModalDialog modal = new ModalDialog(
                editing ? "Edit Vehicle #" + existing.getVehicleId() : "Register New Vehicle",
                ModalDialog.Kind.FORM, 840);

        // ---------------- segmented toggle: vehicle class
        ToggleGroup group = new ToggleGroup();
        ToggleButton carTab = segment("CAR", group);
        ToggleButton motoTab = segment("MOTORBIKE", group);
        ToggleButton bikeTab = segment("BIKE", group);
        HBox tabs = new HBox(12, carTab, motoTab, bikeTab);

        // ---------------- common fields
        TextField brand = new TextField();
        brand.setPromptText("e.g. Porsche");
        TextField model = new TextField();
        model.setPromptText("e.g. 911 Turbo S");
        TextField year = new TextField();
        year.setPromptText("1985 - 2027");
        TextField price = new TextField();
        price.setPromptText("e.g. 250000.00");
        TextField color = new TextField();
        color.setPromptText("e.g. Black");

        // ---------------- Car fields
        TextField passengers = new TextField();
        passengers.setPromptText("2 - 8");
        ComboBox<String> carTransmission = new ComboBox<>(
                FXCollections.observableArrayList("Automatic", "Manual", "Electric"));
        carTransmission.setPromptText("Select");
        ComboBox<String> fuel = new ComboBox<>(
                FXCollections.observableArrayList("Petrol", "Diesel", "Gas", "Electric"));
        fuel.setPromptText("Select");

        // ---------------- Motorbike fields
        TextField engine = new TextField();
        engine.setPromptText("e.g. 600");
        ComboBox<String> motoTransmission = new ComboBox<>(
                FXCollections.observableArrayList("Manual", "Automatic", "CVT"));
        motoTransmission.setPromptText("Select");

        // ---------------- Bike fields
        ComboBox<String> bikeType = new ComboBox<>(
                FXCollections.observableArrayList("Mountain", "Road", "Hybrid", "BMX", "City"));
        bikeType.setEditable(true);
        bikeType.setPromptText("Select or type");
        CheckBox hasGears = new CheckBox("Has gears");
        TextField gears = new TextField("0");
        gears.setDisable(true);
        // If "has gears" is off, the gear count is disabled and 0 is submitted.
        hasGears.selectedProperty().addListener((obs, oldValue, newValue) -> {
            gears.setDisable(!newValue);
            if (!newValue) {
                gears.setText("0");
            }
        });

        // ---------------- layout: 12-column grid
        GridPane grid = ModalDialog.formGrid();
        ModalDialog.place(grid, ModalDialog.field("Brand", brand), 0, 0, 6);
        ModalDialog.place(grid, ModalDialog.field("Model", model), 6, 0, 6);
        ModalDialog.place(grid, ModalDialog.field("Year", year), 0, 1, 4);
        ModalDialog.place(grid, ModalDialog.field("Price ($)", price), 4, 1, 4);
        ModalDialog.place(grid, ModalDialog.field("Color", color), 8, 1, 4);

        // third row: the fields depend on the selected class (same cells, only one set is shown)
        List<Node> carNodes = new ArrayList<>();
        List<Node> motoNodes = new ArrayList<>();
        List<Node> bikeNodes = new ArrayList<>();

        carNodes.add(ModalDialog.field("Passengers (2\u20138)", passengers));
        carNodes.add(ModalDialog.field("Transmission", carTransmission));
        carNodes.add(ModalDialog.field("Fuel Type", fuel));

        motoNodes.add(ModalDialog.field("Engine Capacity (cc)", engine));
        motoNodes.add(ModalDialog.field("Transmission", motoTransmission));

        bikeNodes.add(ModalDialog.field("Bike Type", bikeType));
        bikeNodes.add(ModalDialog.field("Gears", hasGears));
        bikeNodes.add(ModalDialog.field("Number of Gears", gears));

        for (List<Node> nodes : List.of(carNodes, motoNodes, bikeNodes)) {
            for (int i = 0; i < nodes.size(); i++) {
                ModalDialog.place(grid, nodes.get(i), i * 4, 2, 4);
            }
        }

        // ---------------- validation banner
        Label banner = ModalDialog.errorBanner();

        // ---------------- photo (optional): preview + Choose / Remove
        File[] newImage = {null};                                   // picture picked in this dialog
        String[] currentImage = {editing ? existing.getImagePath() : null};   // already stored picture
        StackPane preview = new StackPane();
        Label imageName = new Label();
        imageName.getStyleClass().add("muted");
        Button chooseImage = new Button("Choose Image...");
        Button removeImage = new Button("Remove Image");
        Runnable refreshImage = () -> {
            preview.getChildren().clear();
            if (newImage[0] != null) {
                preview.getChildren().add(VehicleImages.box(VehicleImages.loadFile(newImage[0], 480, 0), 240, 140));
                imageName.setText(newImage[0].getName());
            } else {
                preview.getChildren().add(VehicleImages.box(currentImage[0], 240, 140));
                imageName.setText(currentImage[0] == null ? "No image selected" : "Current image");
            }
            removeImage.setDisable(newImage[0] == null && currentImage[0] == null);
        };
        chooseImage.setOnAction(event -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose vehicle image");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", VehicleImages.FILE_PATTERNS));
            File file = chooser.showOpenDialog(modal.getStage());
            if (file != null) {
                if (file.length() > VehicleImages.MAX_BYTES) {
                    ModalDialog.setBanner(banner, "The image is larger than 10 MB.");
                    return;
                }
                newImage[0] = file;
                refreshImage.run();
            }
        });
        removeImage.setOnAction(event -> {
            newImage[0] = null;
            currentImage[0] = null;
            refreshImage.run();
        });
        HBox imageRow = new HBox(18, preview, new VBox(10, chooseImage, removeImage, imageName));
        ModalDialog.place(grid, ModalDialog.field("Vehicle Image (optional)", imageRow), 0, 3, 12);
        refreshImage.run();

        // show only the fields of the selected class
        Consumer<String> showType = type -> {
            setShown(carNodes, "CAR".equals(type));
            setShown(motoNodes, "MOTORBIKE".equals(type));
            setShown(bikeNodes, "BIKE".equals(type));
        };
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                group.selectToggle(oldToggle);      // one tab is always selected
            } else {
                showType.accept((String) newToggle.getUserData());
            }
        });

        modal.getBody().getChildren().addAll(
                ModalDialog.field("Vehicle Class", tabs),
                grid,
                banner);

        // ---------------- start state
        carTab.setSelected(true);
        showType.accept("CAR");

        if (editing) {
            fillForm(existing, group, carTab, motoTab, bikeTab, brand, model, year, price, color,
                    passengers, carTransmission, fuel, engine, motoTransmission, bikeType, hasGears, gears);
            // the class cannot change while editing
            for (ToggleButton tab : List.of(carTab, motoTab, bikeTab)) {
                if (!tab.isSelected()) {
                    tab.setDisable(true);
                }
            }
        }

        // ---------------- footer buttons
        Vehicle[] built = new Vehicle[1];
        modal.addButton("Cancel", "modal-btn-cancel", modal::close);
        modal.addButton(editing ? "Save Changes" : "Add to Inventory", "modal-btn-primary", () -> {
            try {
                int id = editing ? existing.getVehicleId() : 0;
                String type = (String) group.getSelectedToggle().getUserData();
                int yearValue = Integer.parseInt(year.getText().trim());
                BigDecimal priceValue = new BigDecimal(price.getText().trim());

                Vehicle created;
                if (type.equals("CAR")) {
                    created = new Car(id, brand.getText(), model.getText(), yearValue, priceValue,
                            color.getText(), true,
                            Integer.parseInt(passengers.getText().trim()),
                            carTransmission.getValue(), fuel.getValue());
                } else if (type.equals("BIKE")) {
                    boolean withGears = hasGears.isSelected();
                    int gearCount = withGears ? Integer.parseInt(gears.getText().trim()) : 0;
                    created = new Bike(id, brand.getText(), model.getText(), yearValue, priceValue,
                            color.getText(), true,
                            bikeType.getEditor().getText(), withGears, gearCount);
                } else {
                    created = new Motorbike(id, brand.getText(), model.getText(), yearValue, priceValue,
                            color.getText(), true,
                            Integer.parseInt(engine.getText().trim()),
                            motoTransmission.getValue());
                }
                // picture: keep the stored one, or copy the newly chosen file (only after validation passed)
                String imageFile = currentImage[0];
                if (newImage[0] != null) {
                    imageFile = VehicleImages.store(newImage[0]);
                }
                created.setImagePath(imageFile);
                built[0] = created;
                modal.close();
            } catch (IOException e) {
                ModalDialog.setBanner(banner, "Could not save the image: " + e.getMessage());
            } catch (NumberFormatException e) {
                ModalDialog.setBanner(banner,
                        "Year, price, passengers, gears and engine capacity must be valid numbers.");
            } catch (IllegalArgumentException e) {
                ModalDialog.setBanner(banner, e.getMessage());
            }
        }).setDefaultButton(true);

        modal.focusOnShow(brand);
        modal.showAndWait();
        return Optional.ofNullable(built[0]);
    }

    // ------------------------------------------------------------------ helpers

    private static ToggleButton segment(String text, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.setUserData(text);
        button.getStyleClass().add("seg-toggle");
        button.setMinWidth(0);
        button.setPrefWidth(100);
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        return button;
    }

    private static void setShown(List<Node> nodes, boolean shown) {
        for (Node node : nodes) {
            node.setVisible(shown);
            node.setManaged(shown);
        }
    }

    private static void fillForm(Vehicle existing, ToggleGroup group,
                                 ToggleButton carTab, ToggleButton motoTab, ToggleButton bikeTab,
                                 TextField brand, TextField model, TextField year, TextField price, TextField color,
                                 TextField passengers, ComboBox<String> carTransmission, ComboBox<String> fuel,
                                 TextField engine, ComboBox<String> motoTransmission,
                                 ComboBox<String> bikeType, CheckBox hasGears, TextField gears) {
        brand.setText(existing.getBrand());
        model.setText(existing.getModel());
        year.setText(String.valueOf(existing.getYear()));
        price.setText(existing.getPrice().toPlainString());
        color.setText(existing.getColor());

        if (existing instanceof Car car) {
            carTab.setSelected(true);
            passengers.setText(String.valueOf(car.getNumberOfPassenger()));
            carTransmission.setValue(matchIgnoreCase(carTransmission, car.getTransmissionType()));
            fuel.setValue(matchIgnoreCase(fuel, car.getFuelType()));
        } else if (existing instanceof Bike bike) {
            bikeTab.setSelected(true);
            bikeType.setValue(bike.getBikeType());
            hasGears.setSelected(bike.hasGears());
            gears.setText(String.valueOf(bike.getNumberOfGears()));
        } else if (existing instanceof Motorbike moto) {
            motoTab.setSelected(true);
            engine.setText(String.valueOf(moto.getEngineCapacity()));
            motoTransmission.setValue(matchIgnoreCase(motoTransmission, moto.getTransmissionType()));
        }
    }

    /** Returns the list item that equals the text (ignoring case), so the ComboBox shows it. */
    private static String matchIgnoreCase(ComboBox<String> box, String text) {
        for (String item : box.getItems()) {
            if (item.equalsIgnoreCase(text)) {
                return item;
            }
        }
        return text;
    }
}
