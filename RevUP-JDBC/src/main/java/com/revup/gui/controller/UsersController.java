package com.revup.gui.controller;

import com.revup.dao.UserDAO;
import com.revup.gui.dialog.RegisterDialog;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.model.User;
import com.revup.service.AuthService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Optional;

/**
 * Manager-only. Same operations as the console "Manage users" menu:
 * register (AuthService.registerByManager), change full name, delete.
 * Password hashes are never shown.
 */
public class UsersController {

    @FXML private Label countLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML private TableView<User> table;
    @FXML private TableColumn<User, String> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colRole;

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        if (!SessionManager.isManager()) {      // second line of defence; the shell already blocks this
            return;
        }
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getUserId())));
        colUsername.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colFullName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().replace('_', ' ')));

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        editButton.setDisable(true);
        deleteButton.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            editButton.setDisable(selected == null);
            deleteButton.setDisable(selected == null);
        });
        loadUsers();
    }

    private void loadUsers() {
        Async.run(
                userDAO::getAllUsers,
                list -> {
                    table.setItems(FXCollections.observableArrayList(list));
                    countLabel.setText(list.size() + " user(s)");
                },
                AlertHelper::errorFrom);
    }

    @FXML
    private void handleRegister() {
        if (!SessionManager.isManager()) {
            return;
        }
        User manager = SessionManager.getCurrentUser();
        RegisterDialog.show().ifPresent(registration -> Async.run(
                () -> authService.registerByManager(
                        manager.getUsername(),
                        registration.managerPassword(),
                        registration.newUser(),
                        registration.newPassword()),
                created -> {
                    AlertHelper.info("User registered", "Account '" + created.getUsername() + "' was created.");
                    loadUsers();
                },
                AlertHelper::errorFrom));
    }

    @FXML
    private void handleEditName() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        Optional<String> result = AlertHelper.prompt("Edit Full Name",
                "New full name for " + selected.getUsername(), selected.getFullName());
        if (result.isEmpty()) {
            return;
        }
        String newName = result.get();

        Async.run(
                () -> {
                    // Load a fresh copy, change only the name; UserDAO.updateUser keeps the existing hash.
                    User user = userDAO.getUserById(selected.getUserId());
                    if (user == null) {
                        return false;
                    }
                    user.setFullName(newName);
                    return userDAO.updateUser(user);
                },
                updated -> {
                    if (updated) {
                        AlertHelper.info("User updated", "The full name was updated.");
                    } else {
                        AlertHelper.error("The user was not updated. It may no longer exist.");
                    }
                    loadUsers();
                },
                AlertHelper::errorFrom);
    }

    /** Same safety rules as Main.manageUsers(): not yourself, not the last Manager. */
    @FXML
    private void handleDelete() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (!SessionManager.isManager() || selected == null) {
            return;
        }
        if (selected.getUserId() == SessionManager.getCurrentUser().getUserId()) {
            AlertHelper.error("You cannot delete your own logged-in account.");
            return;
        }
        if ("MANAGER".equals(selected.getRole())) {
            List<User> users = table.getItems();
            long managers = users.stream().filter(u -> "MANAGER".equals(u.getRole())).count();
            if (managers <= 1) {
                AlertHelper.error("You cannot delete the last Manager.");
                return;
            }
        }
        if (!AlertHelper.confirm("Delete user", "Delete the account '" + selected.getUsername() + "'?")) {
            return;
        }
        Async.run(
                () -> userDAO.deleteUser(selected.getUserId()),
                deleted -> {
                    if (deleted) {
                        AlertHelper.info("User deleted", "The account was deleted.");
                    } else {
                        AlertHelper.error("The account could not be deleted. "
                                + "Users who already made sales cannot be deleted.");
                    }
                    loadUsers();
                },
                AlertHelper::errorFrom);
    }
}
