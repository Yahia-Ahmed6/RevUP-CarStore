package com.revup.gui.controller;

import com.revup.gui.navigation.SceneManager;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

/**
 * The main frame after login: sidebar + top bar + a content area.
 * Clicking a sidebar button loads another FXML screen into the content area.
 * Role rules: Users and Reports are manager-only, New Sale is sales-employee-only.
 */
public class ShellController {

    @FXML private StackPane content;
    @FXML private Label pageTitle;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;

    @FXML private Button navDashboard;
    @FXML private Button navVehicles;
    @FXML private Button navCustomers;
    @FXML private Button navSales;
    @FXML private Button navNewSale;
    @FXML private Button navUsers;
    @FXML private Button navReports;
    @FXML private Button navProfile;

    private final Map<String, Button> navButtons = new HashMap<>();

    @FXML
    private void initialize() {
        User user = SessionManager.getCurrentUser();
        userNameLabel.setText(user.getFullName());
        userRoleLabel.setText(user.getRole().replace('_', ' '));

        navButtons.put("Dashboard", navDashboard);
        navButtons.put("Vehicles", navVehicles);
        navButtons.put("Customers", navCustomers);
        navButtons.put("SalesHistory", navSales);
        navButtons.put("NewSale", navNewSale);
        navButtons.put("Users", navUsers);
        navButtons.put("Reports", navReports);
        navButtons.put("Profile", navProfile);

        boolean manager = SessionManager.isManager();
        setShown(navUsers, manager);
        setShown(navReports, manager);
        setShown(navNewSale, !manager);
        navSales.setText(manager ? "Sales" : "Sales History");
    }

    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    /** Is the logged-in user allowed to open this screen? */
    private boolean isAllowed(String screen) {
        return switch (screen) {
            case "Users", "Reports" -> SessionManager.isManager();
            case "NewSale" -> SessionManager.isSalesEmployee();
            default -> true;
        };
    }

    public void show(String screen) {
        if (!isAllowed(screen)) {
            AlertHelper.error("You do not have access to this screen.");
            return;
        }
        Parent view = SceneManager.loadView(screen);
        content.getChildren().setAll(view);

        pageTitle.setText(switch (screen) {
            case "SalesHistory" -> SessionManager.isManager() ? "Sales" : "Sales History";
            case "NewSale" -> "New Sale";
            case "Users" -> "User Management";
            default -> screen;
        });

        // Highlight the active sidebar button (CSS class "nav-active").
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("nav-active");
            if (entry.getKey().equals(screen)) {
                entry.getValue().getStyleClass().add("nav-active");
            }
        }
    }

    @FXML private void goDashboard() { show("Dashboard"); }
    @FXML private void goVehicles()  { show("Vehicles"); }
    @FXML private void goCustomers() { show("Customers"); }
    @FXML private void goSales()     { show("SalesHistory"); }
    @FXML private void goNewSale()   { show("NewSale"); }
    @FXML private void goUsers()     { show("Users"); }
    @FXML private void goReports()   { show("Reports"); }
    @FXML private void goProfile()   { show("Profile"); }

    @FXML
    private void handleLogout() {
        SessionManager.clear();          // forget the user and their privileges
        SceneManager.showLogin();
    }
}
