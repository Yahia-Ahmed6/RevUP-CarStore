package com.revup.gui.controller;

import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.Fmt;
import com.revup.model.User;
import com.revup.service.ReportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Manager-only. Shows the real output of the four ReportService reports.
 * The *Data methods return rows (column name -> value); ReportService itself
 * checks that the user is a Manager.
 */
public class ReportsController {

    @FXML private TableView<Map<String, Object>> inventoryTable;
    @FXML private TableView<Map<String, Object>> salesTable;
    @FXML private HBox revenueBox;
    @FXML private TableView<Map<String, Object>> topCustomersTable;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        if (!SessionManager.isManager()) {
            return;
        }
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        topCustomersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        loadReports();
    }

    @FXML
    private void handleRefresh() {
        loadReports();
    }

    private void loadReports() {
        User user = SessionManager.getCurrentUser();

        Async.run(() -> reportService.inventoryData(user),
                rows -> fillTable(inventoryTable, rows), AlertHelper::errorFrom);

        Async.run(() -> reportService.salesData(user),
                rows -> fillTable(salesTable, rows), AlertHelper::errorFrom);

        Async.run(() -> reportService.revenueData(user),
                this::fillRevenue, AlertHelper::errorFrom);

        Async.run(() -> reportService.topCustomersData(user),
                rows -> fillTable(topCustomersTable, rows), AlertHelper::errorFrom);
    }

    /** Builds the columns from the keys of the first row, then fills the rows. */
    private void fillTable(TableView<Map<String, Object>> table, List<Map<String, Object>> rows) {
        table.getColumns().clear();
        table.setPlaceholder(new Label("No data yet."));
        if (!rows.isEmpty()) {
            for (String key : rows.get(0).keySet()) {
                TableColumn<Map<String, Object>, String> column = new TableColumn<>(key);
                column.setCellValueFactory(c -> new SimpleStringProperty(format(c.getValue().get(key))));
                table.getColumns().add(column);
            }
        }
        table.setItems(FXCollections.observableArrayList(rows));
    }

    /** Revenue is one row of totals: shown as summary cards. */
    private void fillRevenue(List<Map<String, Object>> rows) {
        revenueBox.getChildren().clear();
        if (rows.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Object> entry : rows.get(0).entrySet()) {
            Label title = new Label(entry.getKey());
            title.getStyleClass().add("card-title");
            Label value = new Label(format(entry.getValue()));
            value.getStyleClass().add("card-value");
            VBox card = new VBox(6, title, value);
            card.getStyleClass().add("card");
            card.setPrefWidth(240);
            revenueBox.getChildren().add(card);
        }
    }

    private String format(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof BigDecimal money) {
            return Fmt.money(money);
        }
        return String.valueOf(value);
    }
}
