package com.revup.gui.controller;

import com.revup.dao.CustomerDAO;
import com.revup.dao.VehicleDAO;
import com.revup.gui.dialog.ReceiptDialog;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.Customer;
import com.revup.model.Sale;
import com.revup.model.SalesEmployee;
import com.revup.model.Vehicle;
import com.revup.service.CarStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Guided sale in 3 steps: 1) customer  2) available vehicle  3) review + confirm.
 * The estimate in step 3 only uses the model's own Sale calculation; the REAL sale
 * is done once by CarStore.makeSale(customerId, vehicleId, currentUser.getUserId()).
 */
public class NewSaleController {

    @FXML private Label stepLabel;
    @FXML private javafx.scene.layout.VBox customerPane;
    @FXML private javafx.scene.layout.VBox vehiclePane;
    @FXML private javafx.scene.layout.VBox reviewPane;

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, String> cId;
    @FXML private TableColumn<Customer, String> cName;
    @FXML private TableColumn<Customer, String> cPhone;
    @FXML private TableColumn<Customer, String> cCategory;
    @FXML private TableColumn<Customer, String> cTotal;

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, String> vId;
    @FXML private TableColumn<Vehicle, String> vType;
    @FXML private TableColumn<Vehicle, String> vName;
    @FXML private TableColumn<Vehicle, String> vColor;
    @FXML private TableColumn<Vehicle, String> vPrice;

    @FXML private Label rCustomer;
    @FXML private Label rCategory;
    @FXML private Label rVehicle;
    @FXML private Label rEmployee;
    @FXML private Label rOriginal;
    @FXML private Label rRate;
    @FXML private Label rDiscount;
    @FXML private Label rFinal;

    @FXML private Button backButton;
    @FXML private Button nextButton;
    @FXML private Button confirmButton;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final CarStore carStore = new CarStore();

    private int step = 1;
    private Customer selectedCustomer;
    private Vehicle selectedVehicle;

    @FXML
    private void initialize() {
        cId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCustomerId())));
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        cPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        cCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().name()));
        cTotal.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getTotalPurchases())));
        cTotal.setStyle("-fx-alignment: CENTER-RIGHT;");

        vId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVehicleId())));
        vType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType()));
        vName.setCellValueFactory(c -> new SimpleStringProperty(VehicleInfo.name(c.getValue())));
        vColor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getColor()));
        vPrice.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getPrice())));
        vPrice.setStyle("-fx-alignment: CENTER-RIGHT;");

        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        vehicleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        customerTable.setPlaceholder(new Label("No customers. Ask a manager to add one."));
        vehicleTable.setPlaceholder(new Label("No vehicles are currently available."));

        loadData();
        showStep(1);
    }

    /** Loads real customers and ONLY the currently available vehicles. */
    private void loadData() {
        Async.run(
                customerDAO::getAllCustomers,
                list -> customerTable.setItems(FXCollections.observableArrayList(list)),
                AlertHelper::errorFrom);

        Async.run(
                vehicleDAO::getAllVehicles,
                list -> {
                    List<Vehicle> available = new ArrayList<>();
                    for (Vehicle vehicle : list) {
                        if (vehicle.isAvailable()) {
                            available.add(vehicle);
                        }
                    }
                    vehicleTable.setItems(FXCollections.observableArrayList(available));
                },
                AlertHelper::errorFrom);
    }

    // ---------------- Steps ----------------

    private void showStep(int newStep) {
        step = newStep;
        setShown(customerPane, step == 1);
        setShown(vehiclePane, step == 2);
        setShown(reviewPane, step == 3);

        switch (step) {
            case 1 -> stepLabel.setText("Step 1 of 3 - Select the customer");
            case 2 -> stepLabel.setText("Step 2 of 3 - Select an available vehicle");
            default -> stepLabel.setText("Step 3 of 3 - Review and confirm");
        }
        backButton.setDisable(step == 1);
        setShown(nextButton, step < 3);
        setShown(confirmButton, step == 3);
        confirmButton.setDisable(false);
    }

    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void handleBack() {
        if (step > 1) {
            showStep(step - 1);
        }
    }

    @FXML
    private void handleNext() {
        if (step == 1) {
            selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
            if (selectedCustomer == null) {
                AlertHelper.error("Please select a customer.");
                return;
            }
            showStep(2);
        } else if (step == 2) {
            selectedVehicle = vehicleTable.getSelectionModel().getSelectedItem();
            if (selectedVehicle == null) {
                AlertHelper.error("Please select a vehicle.");
                return;
            }
            fillReview();
            showStep(3);
        }
    }

    /** Step 3 preview. It is only an ESTIMATE; the backend calculates the real values. */
    private void fillReview() {
        SalesEmployee employee = (SalesEmployee) SessionManager.getCurrentUser();
        Sale estimate = new Sale(0, selectedCustomer, selectedVehicle, employee, LocalDate.now());

        rCustomer.setText(selectedCustomer.getName());
        rCategory.setText(selectedCustomer.getCategory().name());
        rVehicle.setText(VehicleInfo.name(selectedVehicle) + "  -  " + selectedVehicle.getVehicleType());
        rEmployee.setText(employee.getFullName());
        rOriginal.setText(Fmt.money(estimate.getOriginalPrice()));
        rRate.setText(selectedCustomer.getDiscountRate()
                .multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%");
        rDiscount.setText("- " + Fmt.money(estimate.getDiscountAmount()));
        rFinal.setText(Fmt.money(estimate.getFinalPrice()));
    }

    // ---------------- Confirm ----------------

    /** The real sale. Called once per click; the button is disabled right away. */
    @FXML
    private void handleConfirm() {
        if (!SessionManager.isSalesEmployee()) {
            AlertHelper.error("Only Sales Employees can make sales.");
            return;
        }
        confirmButton.setDisable(true);
        backButton.setDisable(true);

        int customerId = selectedCustomer.getCustomerId();
        int vehicleId = selectedVehicle.getVehicleId();
        int employeeId = SessionManager.getCurrentUser().getUserId();   // always the logged-in employee

        Async.run(
                () -> carStore.makeSale(customerId, vehicleId, employeeId),
                sale -> {
                    ReceiptDialog.show(sale, "Sale Receipt");
                    resetAfterSale();
                },
                error -> {
                    AlertHelper.errorFrom(error);
                    // Reload so the lists show the real database state, and start again.
                    resetAfterSale();
                });
    }

    private void resetAfterSale() {
        selectedCustomer = null;
        selectedVehicle = null;
        loadData();
        showStep(1);
    }
}
