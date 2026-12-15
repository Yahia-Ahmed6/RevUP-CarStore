package com.revup.gui.controller;

import com.revup.dao.SaleDAO;
import com.revup.gui.dialog.ReceiptDialog;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.Sale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Read-only sales history. Prices are the STORED values of each sale. */
public class SalesHistoryController {

    @FXML private Label countLabel;
    @FXML private TableView<Sale> table;
    @FXML private TableColumn<Sale, String> colId;
    @FXML private TableColumn<Sale, String> colDate;
    @FXML private TableColumn<Sale, String> colCustomer;
    @FXML private TableColumn<Sale, String> colVehicle;
    @FXML private TableColumn<Sale, String> colEmployee;
    @FXML private TableColumn<Sale, String> colOriginal;
    @FXML private TableColumn<Sale, String> colDiscount;
    @FXML private TableColumn<Sale, String> colFinal;

    private final SaleDAO saleDAO = new SaleDAO();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getSaleId())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSaleDate().toString()));
        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomer().getName()));
        colVehicle.setCellValueFactory(c -> new SimpleStringProperty(VehicleInfo.name(c.getValue().getVehicle())));
        colEmployee.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmployee().getFullName()));
        colOriginal.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getOriginalPrice())));
        colDiscount.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getDiscountAmount())));
        colFinal.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getFinalPrice())));
        colOriginal.setStyle("-fx-alignment: CENTER-RIGHT;");
        colDiscount.setStyle("-fx-alignment: CENTER-RIGHT;");
        colFinal.setStyle("-fx-alignment: CENTER-RIGHT;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No sales recorded yet."));

        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleDetails();
            }
        });
        loadSales();
    }

    private void loadSales() {
        Async.run(
                saleDAO::getAllSales,
                list -> {
                    List<Sale> newestFirst = new ArrayList<>(list);
                    Collections.reverse(newestFirst);
                    table.setItems(FXCollections.observableArrayList(newestFirst));
                    countLabel.setText(list.size() + " sale(s)");
                },
                AlertHelper::errorFrom);
    }

    @FXML
    private void handleRefresh() {
        loadSales();
    }

    @FXML
    private void handleDetails() {
        Sale sale = table.getSelectionModel().getSelectedItem();
        if (sale == null) {
            AlertHelper.info("Sale details", "Select a sale first.");
            return;
        }
        ReceiptDialog.show(sale, "Sale Details");
    }
}
