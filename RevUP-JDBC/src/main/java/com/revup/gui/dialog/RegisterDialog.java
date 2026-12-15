package com.revup.gui.dialog;

import com.revup.model.Manager;
import com.revup.model.SalesEmployee;
import com.revup.model.User;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * Register a new account. AuthService.registerByManager() re-checks the manager's
 * username + password, so the manager must type their password here (it is never stored).
 */
public class RegisterDialog {

    /** The values the dialog collects. */
    public record Registration(User newUser, String newPassword, String managerPassword) {}

    public static Optional<Registration> show() {
        ModalDialog modal = new ModalDialog("Register New User", ModalDialog.Kind.FORM, 740);

        // role: two segmented buttons (one is always selected)
        ToggleGroup roleGroup = new ToggleGroup();
        ToggleButton salesRole = new ToggleButton("Sales Employee");
        ToggleButton managerRole = new ToggleButton("Manager");
        for (ToggleButton button : new ToggleButton[]{salesRole, managerRole}) {
            button.setToggleGroup(roleGroup);
            button.getStyleClass().add("segment-button");
            button.setPrefWidth(200);              // same width for both
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }
        salesRole.setSelected(true);
        // clicking the selected button again must not leave the group empty
        roleGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                old.setSelected(true);
            }
        });
        HBox roleRow = new HBox(8, salesRole, managerRole);
        roleRow.getStyleClass().add("segment-row");
        TextField username = new TextField();
        username.setPromptText("e.g. sara.ali");
        TextField fullName = new TextField();
        fullName.setPromptText("e.g. Sara Ali");
        PasswordField password = new PasswordField();
        password.setPromptText("8 - 72 characters");
        PasswordField confirm = new PasswordField();
        PasswordField managerPassword = new PasswordField();

        GridPane grid = ModalDialog.formGrid();
        ModalDialog.place(grid, ModalDialog.field("Full Name", fullName), 0, 0, 12);
        ModalDialog.place(grid, ModalDialog.field("Username", username), 0, 1, 12);
        ModalDialog.place(grid, ModalDialog.field("Password", password), 0, 2, 6);
        ModalDialog.place(grid, ModalDialog.field("Confirm Password", confirm), 6, 2, 6);

        // shaded "Manager Authorization" box (same idea as the register screen design)
        Label hint = new Label("Enter YOUR password (the logged-in manager) to approve this registration.");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);
        VBox authBox = new VBox(8, ModalDialog.sectionTitle("MANAGER AUTHORIZATION"), hint,
                ModalDialog.field("Your Password (approval)", managerPassword));
        authBox.getStyleClass().add("auth-box");

        Label banner = ModalDialog.errorBanner();

        modal.getBody().getChildren().addAll(
                authBox,
                ModalDialog.sectionTitle("ACCOUNT ROLE"), roleRow,
                ModalDialog.sectionTitle("ACCOUNT DETAILS"), grid,
                banner);

        Registration[] built = new Registration[1];
        modal.addButton("Cancel", "modal-btn-cancel", modal::close);
        modal.addButton("Register User", "modal-btn-primary", () -> {
            try {
                if (!password.getText().equals(confirm.getText())) {
                    throw new IllegalArgumentException("Passwords do not match.");
                }
                if (managerPassword.getText().isEmpty()) {
                    throw new IllegalArgumentException("Enter your own password to approve.");
                }
                // The password hash is set later by AuthService, so null for now (same as Main.java).
                User newUser;
                if (roleGroup.getSelectedToggle() == managerRole) {
                    newUser = new Manager(0, username.getText(), null, fullName.getText());
                } else {
                    newUser = new SalesEmployee(0, username.getText(), null, fullName.getText());
                }
                built[0] = new Registration(newUser, password.getText(), managerPassword.getText());
                modal.close();
            } catch (IllegalArgumentException e) {
                ModalDialog.setBanner(banner, e.getMessage());
            }
        }).setDefaultButton(true);

        modal.focusOnShow(username);
        modal.showAndWait();
        return Optional.ofNullable(built[0]);
    }
}
