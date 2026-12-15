package com.revup.gui.controller;

import com.revup.dao.UserDAO;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.Async;
import com.revup.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Optional;

/** Shows the logged-in account. The full name can be changed (UserDAO.updateUser). */
public class ProfileController {

    @FXML private Label idLabel;
    @FXML private Label usernameLabel;
    @FXML private Label fullNameLabel;
    @FXML private Label roleLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void initialize() {
        showUser();
    }

    private void showUser() {
        User user = SessionManager.getCurrentUser();
        idLabel.setText(String.valueOf(user.getUserId()));
        usernameLabel.setText(user.getUsername());
        fullNameLabel.setText(user.getFullName());
        roleLabel.setText(user.getRole().replace('_', ' '));
    }

    @FXML
    private void handleEditName() {
        User user = SessionManager.getCurrentUser();
        Optional<String> result = AlertHelper.prompt("Edit Full Name", "Your full name", user.getFullName());
        if (result.isEmpty()) {
            return;
        }
        String newName = result.get();
        String oldName = user.getFullName();

        Async.run(
                () -> {
                    user.setFullName(newName);          // validates (more than 3 characters)
                    boolean updated = false;
                    try {
                        updated = userDAO.updateUser(user);
                    } finally {
                        if (!updated) {
                            user.setFullName(oldName);  // keep the old name if saving failed
                        }
                    }
                    return updated;
                },
                updated -> {
                    if (updated) {
                        AlertHelper.info("Profile updated", "Your name was updated.");
                    } else {
                        AlertHelper.error("Your profile was not updated.");
                    }
                    showUser();
                },
                AlertHelper::errorFrom);
    }
}
