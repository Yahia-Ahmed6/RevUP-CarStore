package com.revup.gui.controller;

import com.revup.dao.CustomerDAO;
import com.revup.gui.dialog.CustomerDialog;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.Fmt;
import com.revup.model.Customer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;

/** Customers: everyone can view; only the Manager can add / edit / delete. */
public class CustomersController {

    @FXML private HBox managerActions;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Label countLabel;

    @FXML private TableView<Customer> table;
    @FXML private TableColumn<Customer, String> colId;
    @FXML private TableColumn<Customer, String> colName;
    @FXML private TableColumn<Customer, String> colPhone;
    @FXML private TableColumn<Customer, String> colEmail;
    @FXML private TableColumn<Customer, String> colTotal;
    @FXML private TableColumn<Customer, String> colCategory;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCustomerId())));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getTotalPurchases())));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().name()));
        colTotal.setStyle("-fx-alignment: CENTER-RIGHT;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No customers yet."));

        boolean manager = SessionManager.isManager();
        managerActions.setVisible(manager);
        managerActions.setManaged(manager);

        editButton.setDisable(true);
        deleteButton.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            editButton.setDisable(selected == null);
            deleteButton.setDisable(selected == null);
        });

        loadCustomers();
    }

    private void loadCustomers() {
        Async.run(
                customerDAO::getAllCustomers,
                list -> {
                    table.setItems(FXCollections.observableArrayList(list));
                    countLabel.setText(list.size() + " customer(s)");
                },
                AlertHelper::errorFrom);
    }

    @FXML
    private void handleAdd() {
        if (!SessionManager.isManager()) {
            return;
        }
        CustomerDialog.show(null).ifPresent(customer -> Async.run(
                () -> {
                    customerDAO.addCustomer(customer);
                    return customer.getCustomerId();
                },
                newId -> {
                    AlertHelper.info("Customer added", "Customer #" + newId + " was added.");
                    loadCustomers();
                },
                AlertHelper::errorFrom));
    }

    @FXML
    private void handleEdit() {
        Customer selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        CustomerDialog.show(selected).ifPresent(customer -> Async.run(
                () -> customerDAO.updateCustomer(customer),
                updated -> {
                    if (updated) {
                        AlertHelper.info("Customer updated", "The customer was updated.");
                    } else {
                        AlertHelper.error("The customer was not updated. It may no longer exist.");
                    }
                    loadCustomers();
                },
                AlertHelper::errorFrom));
    }

    @FXML
    private void handleDelete() {
        Customer selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        if (!AlertHelper.confirm("Delete customer", "Delete " + selected.getName() + "?")) {
            return;
        }
        Async.run(
                () -> customerDAO.deleteCustomer(selected.getCustomerId()),
                deleted -> {
                    if (deleted) {
                        AlertHelper.info("Customer deleted", "The customer was deleted.");
                    } else {
                        AlertHelper.error("The customer could not be deleted. "
                                + "Customers who already have sales cannot be deleted.");
                    }
                    loadCustomers();
                },
                AlertHelper::errorFrom);
    }
}
