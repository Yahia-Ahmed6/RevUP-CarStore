package com.revup.gui.controller;

import com.revup.dao.CustomerDAO;
import com.revup.dao.SaleDAO;
import com.revup.dao.VehicleDAO;
import com.revup.gui.navigation.SceneManager;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.gui.util.CoverImage;
import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.Customer;
import com.revup.model.Sale;
import com.revup.model.Vehicle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dashboard: every number comes from the database (DAO lists), nothing is hardcoded. */
public class DashboardController {

    @FXML private StackPane heroPane;
    @FXML private ImageView heroImage;
    @FXML private Label heroCaption;
    @FXML private Label heroText;
    @FXML private Label welcomeLabel;
    @FXML private FlowPane cardPane;
    @FXML private HBox shortcutBox;
    @FXML private TableView<Sale> recentTable;
    @FXML private TableColumn<Sale, String> colId;
    @FXML private TableColumn<Sale, String> colDate;
    @FXML private TableColumn<Sale, String> colCustomer;
    @FXML private TableColumn<Sale, String> colVehicle;
    @FXML private TableColumn<Sale, String> colFinal;

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private record Data(List<Vehicle> vehicles, List<Customer> customers, List<Sale> sales) {}

    @FXML
    private void initialize() {
        welcomeLabel.setText("Welcome back, " + SessionManager.getCurrentUser().getFullName());
        heroCaption.setText(SessionManager.isManager() ? "REVUP INVENTORY HUB  \u00B7  MANAGER SUITE"
                                                       : "REVUP INVENTORY HUB  \u00B7  SALES SUITE");

        // round the corners of the hero photo (the photo itself comes from main.css: .hero-banner)
        Rectangle heroClip = new Rectangle();
        heroClip.setArcWidth(32);
        heroClip.setArcHeight(32);
        heroClip.widthProperty().bind(heroPane.widthProperty());
        heroClip.heightProperty().bind(heroPane.heightProperty());
        heroPane.setClip(heroClip);
        CoverImage.fill(heroImage, heroPane, "/com/revup/gui/images/login_bg.jpeg", 0.62, 0.50);

        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getSaleId())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSaleDate().toString()));
        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomer().getName()));
        colVehicle.setCellValueFactory(c -> new SimpleStringProperty(VehicleInfo.name(c.getValue().getVehicle())));
        colFinal.setCellValueFactory(c -> new SimpleStringProperty(Fmt.money(c.getValue().getFinalPrice())));
        colFinal.setStyle("-fx-alignment: CENTER-RIGHT;");
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        recentTable.setPlaceholder(new Label("No sales recorded yet."));

        // Shortcut buttons (events with setOnAction + lambda, Lecture 8)
        Button vehiclesButton = new Button("Browse Inventory  \u2192");
        vehiclesButton.setOnAction(event -> SceneManager.showScreen("Vehicles"));
        shortcutBox.getChildren().add(vehiclesButton);
        if (SessionManager.isSalesEmployee()) {
            Button newSale = new Button("+ New Sale");
            newSale.getStyleClass().add("primary-button");
            newSale.setOnAction(event -> SceneManager.showScreen("NewSale"));
            shortcutBox.getChildren().add(0, newSale);
        }

        Async.run(
                () -> new Data(vehicleDAO.getAllVehicles(), customerDAO.getAllCustomers(), saleDAO.getAllSales()),
                this::showData,
                AlertHelper::errorFrom);
    }

    private void showData(Data data) {
        long available = data.vehicles().stream().filter(Vehicle::isAvailable).count();
        long sold = data.vehicles().size() - available;
        BigDecimal revenue = data.sales().stream()
                .map(Sale::getFinalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cardPane.getChildren().clear();
        if (SessionManager.isManager()) {
            cardPane.getChildren().addAll(
                    card("Total Vehicles", String.valueOf(data.vehicles().size())),
                    card("Available Vehicles", String.valueOf(available)),
                    card("Sold Vehicles", String.valueOf(sold)),
                    card("Customers", String.valueOf(data.customers().size())),
                    card("Total Sales", String.valueOf(data.sales().size())),
                    card("Net Revenue", Fmt.money(revenue)));
        } else {
            cardPane.getChildren().addAll(
                    card("Available Vehicles", String.valueOf(available)),
                    card("Customers", String.valueOf(data.customers().size())),
                    card("Sales Recorded", String.valueOf(data.sales().size())));
        }

        // newest 5 sales (the list is ordered by sale_id ascending)
        List<Sale> recent = new ArrayList<>(data.sales());
        Collections.reverse(recent);
        if (recent.size() > 5) {
            recent = recent.subList(0, 5);
        }
        recentTable.setItems(FXCollections.observableArrayList(recent));
    }

    private VBox card(String title, String value) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value");
        VBox box = new VBox(6, titleLabel, valueLabel);
        box.getStyleClass().add("card");
        box.setPrefWidth(220);
        return box;
    }
}
