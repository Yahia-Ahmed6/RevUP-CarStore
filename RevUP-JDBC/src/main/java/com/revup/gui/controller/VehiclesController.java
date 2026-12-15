package com.revup.gui.controller;

import com.revup.dao.VehicleDAO;
import com.revup.gui.dialog.VehicleDetailsDialog;
import com.revup.gui.dialog.VehicleDialog;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleImages;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.SearchCriteria;
import com.revup.model.Vehicle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Vehicles screen: table + search filters (+ add/edit/delete for the Manager).
 * Search uses the existing SearchCriteria.matches(); empty fields = filter not applied.
 */
public class VehiclesController {

    @FXML private TextField brandField;
    @FXML private TextField modelField;
    @FXML private TextField colorField;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private TextField minYearField;
    @FXML private TextField maxYearField;
    @FXML private ComboBox<String> typeBox;
    @FXML private ComboBox<String> availabilityBox;

    @FXML private Label resultLabel;
    @FXML private HBox managerActions;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML private TableView<Vehicle> table;
    @FXML private TableColumn<Vehicle, String> colImage;
    @FXML private TableColumn<Vehicle, String> colId;
    @FXML private TableColumn<Vehicle, String> colType;
    @FXML private TableColumn<Vehicle, String> colBrand;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, String> colYear;
    @FXML private TableColumn<Vehicle, String> colPrice;
    @FXML private TableColumn<Vehicle, String> colColor;
    @FXML private TableColumn<Vehicle, String> colStatus;

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private List<Vehicle> allVehicles = new ArrayList<>();

    @FXML
    private void initialize() {
        typeBox.setItems(FXCollections.observableArrayList("All types", "CAR", "BIKE", "MOTORBIKE"));
        typeBox.getSelectionModel().selectFirst();
        availabilityBox.setItems(FXCollections.observableArrayList("All", "Available", "Sold"));
        availabilityBox.getSelectionModel().selectFirst();

        // small photo thumbnail (or a "No image" placeholder)
        colImage.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getImagePath()));
        colImage.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                setText(null);
                setGraphic(empty ? null : VehicleImages.box(imagePath, 84, 54));
            }
        });
        colImage.setSortable(false);
        table.setFixedCellSize(66);

        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVehicleId())));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType()));
        colBrand.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBrand()));
        colModel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModel()));
        colYear.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getYear())));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getPrice())));
        colColor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getColor()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(VehicleInfo.status(c.getValue())));
        colPrice.setStyle("-fx-alignment: CENTER-RIGHT;");

        // Green "Available" / grey "Sold" text through CSS style classes.
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll("status-available", "status-sold");
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status);
                    getStyleClass().add(status.equals("Available") ? "status-available" : "status-sold");
                }
            }
        });

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No vehicles match the current filters."));

        // Only the Manager sees add / edit / delete.
        boolean manager = SessionManager.isManager();
        managerActions.setVisible(manager);
        managerActions.setManaged(manager);

        // Edit / Delete are only possible for a selected AVAILABLE vehicle
        // (the backend refuses to change sold vehicles).
        editButton.setDisable(true);
        deleteButton.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVehicle, vehicle) -> {
            boolean canChange = vehicle != null && vehicle.isAvailable();
            editButton.setDisable(!canChange);
            deleteButton.setDisable(!canChange);
        });

        // Double-click opens the details (MouseEvent, Lecture 8).
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleDetails();
            }
        });

        loadVehicles();
    }

    /** Reads all vehicles from the database in the background, then applies the filters. */
    private void loadVehicles() {
        Async.run(
                vehicleDAO::getAllVehicles,
                list -> {
                    allVehicles = list;
                    applyFilters();
                },
                AlertHelper::errorFrom);
    }

    // ---------------- Search ----------------

    private String text(TextField field) {
        String value = field.getText();
        return value == null || value.isBlank() ? null : value.trim();
    }

    private SearchCriteria buildCriteria() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setBrand(text(brandField));
        criteria.setModel(text(modelField));
        criteria.setColor(text(colorField));

        if (typeBox.getSelectionModel().getSelectedIndex() > 0) {
            criteria.setVehicleType(typeBox.getValue());
        }
        // minimum first, then maximum (the setters compare them with each other)
        if (text(minPriceField) != null) {
            criteria.setMinPrice(new BigDecimal(text(minPriceField)));
        }
        if (text(maxPriceField) != null) {
            criteria.setMaxPrice(new BigDecimal(text(maxPriceField)));
        }
        if (text(minYearField) != null) {
            criteria.setMinYear(Integer.parseInt(text(minYearField)));
        }
        if (text(maxYearField) != null) {
            criteria.setMaxYear(Integer.parseInt(text(maxYearField)));
        }
        int availability = availabilityBox.getSelectionModel().getSelectedIndex();
        if (availability == 1) {
            criteria.setAvailable(true);
        } else if (availability == 2) {
            criteria.setAvailable(false);
        }
        return criteria;
    }

    private void applyFilters() {
        SearchCriteria criteria;
        try {
            criteria = buildCriteria();
        } catch (NumberFormatException e) {
            AlertHelper.error("Prices and years must be valid numbers.");
            return;
        } catch (IllegalArgumentException e) {
            AlertHelper.error(e.getMessage());
            return;
        }

        List<Vehicle> result = new ArrayList<>();
        for (Vehicle vehicle : allVehicles) {
            if (criteria.matches(vehicle)) {
                result.add(vehicle);
            }
        }
        table.setItems(FXCollections.observableArrayList(result));
        resultLabel.setText(result.size() + " vehicle(s) found");
    }

    @FXML
    private void handleSearch() {
        applyFilters();
    }

    @FXML
    private void handleClear() {
        brandField.clear();
        modelField.clear();
        colorField.clear();
        minPriceField.clear();
        maxPriceField.clear();
        minYearField.clear();
        maxYearField.clear();
        typeBox.getSelectionModel().selectFirst();
        availabilityBox.getSelectionModel().selectFirst();
        applyFilters();
    }

    // ---------------- Details ----------------

    @FXML
    private void handleDetails() {
        Vehicle vehicle = table.getSelectionModel().getSelectedItem();
        if (vehicle == null) {
            AlertHelper.info("Vehicle details", "Select a vehicle first.");
            return;
        }
        VehicleDetailsDialog.show(vehicle);
    }

    // ---------------- Manager actions ----------------

    @FXML
    private void handleAdd() {
        if (!SessionManager.isManager()) {
            return;
        }
        VehicleDialog.show(null).ifPresent(vehicle -> Async.run(
                () -> {
                    vehicleDAO.addVehicle(vehicle);
                    return vehicle.getVehicleId();
                },
                newId -> {
                    AlertHelper.info("Vehicle added", "Vehicle #" + newId + " was added.");
                    loadVehicles();
                },
                AlertHelper::errorFrom));
    }

    @FXML
    private void handleEdit() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        if (!selected.isAvailable()) {
            AlertHelper.error("Sold vehicles cannot be edited.");
            return;
        }
        VehicleDialog.show(selected).ifPresent(vehicle -> Async.run(
                () -> vehicleDAO.updateVehicle(vehicle),
                updated -> {
                    if (updated) {
                        // the old picture file is no longer used if it was replaced / removed
                        if (!Objects.equals(selected.getImagePath(), vehicle.getImagePath())) {
                            VehicleImages.delete(selected.getImagePath());
                        }
                        AlertHelper.info("Vehicle updated", "Vehicle #" + vehicle.getVehicleId() + " was updated.");
                    } else {
                        // the update was refused: drop a newly copied picture again
                        if (!Objects.equals(selected.getImagePath(), vehicle.getImagePath())) {
                            VehicleImages.delete(vehicle.getImagePath());
                        }
                        AlertHelper.error("The vehicle was not updated. It may have been sold or removed.");
                    }
                    loadVehicles();
                },
                AlertHelper::errorFrom));
    }

    @FXML
    private void handleDelete() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        boolean sure = AlertHelper.confirm("Delete vehicle",
                "Delete " + VehicleInfo.name(selected) + " (ID " + selected.getVehicleId() + ")?");
        if (!sure) {
            return;
        }
        Async.run(
                () -> vehicleDAO.deleteVehicle(selected.getVehicleId()),
                deleted -> {
                    if (deleted) {
                        VehicleImages.delete(selected.getImagePath());
                        AlertHelper.info("Vehicle deleted", "The vehicle was deleted.");
                    } else {
                        AlertHelper.error("The vehicle could not be deleted. "
                                + "Sold vehicles and vehicles with a sale record cannot be deleted.");
                    }
                    loadVehicles();
                },
                AlertHelper::errorFrom);
    }
}
