package com.revup.gui.controller;

import com.revup.dao.UserDAO;
import com.revup.gui.navigation.SceneManager;
import com.revup.gui.navigation.SessionManager;
import com.revup.gui.util.Async;
import com.revup.gui.util.AlertHelper;
import com.revup.gui.util.CoverImage;
import com.revup.model.Manager;
import com.revup.service.AuthService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import org.mindrot.jbcrypt.BCrypt;

import java.io.InputStream;

/**
 * Login screen. Three panels share one card; only one is visible:
 *  - loginPane   : normal login (AuthService.login)
 *  - setupPane   : first Manager setup (only when the users table is empty)
 *  - dbErrorPane : database not reachable (shows the reason + Retry)
 */
public class LoginController {

    @FXML private StackPane photoPane;
    @FXML private ImageView photoImage;
    @FXML private ImageView logoImage;
    @FXML private Label logoText;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;

    @FXML private VBox loginPane;
    @FXML private VBox setupPane;
    @FXML private VBox dbErrorPane;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label loginError;

    @FXML private TextField setupUsername;
    @FXML private TextField setupFullName;
    @FXML private PasswordField setupPassword;
    @FXML private PasswordField setupConfirm;
    @FXML private Button createButton;
    @FXML private Label setupError;

    @FXML private Label dbErrorLabel;

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        loadLogo();
        CoverImage.fill(photoImage, photoPane, "/com/revup/gui/images/login_bg.jpeg", 0.72, 0.50);
        checkDatabase();
    }

    // Uses the logo file if it was supplied, otherwise the text "REVUP".
    private void loadLogo() {
        InputStream stream = getClass().getResourceAsStream("/com/revup/gui/images/logo.jpeg");
        if (stream != null) {
            Image logo = new Image(stream);
            logoImage.setImage(logo);
            // the logo file is 16:9 with the "R" in the middle: show a rounded square around it
            double side = logo.getHeight() * 0.8;
            logoImage.setViewport(new Rectangle2D((logo.getWidth() - side) / 2, (logo.getHeight() - side) / 2, side, side));
            Rectangle round = new Rectangle(60, 60);
            round.setArcWidth(18);
            round.setArcHeight(18);
            logoImage.setClip(round);
            logoImage.setVisible(true);
            logoImage.setManaged(true);
            logoText.setVisible(false);
            logoText.setManaged(false);
        }
    }

    /** Is the database reachable, and does at least one user exist? */
    private void checkDatabase() {
        showPane(null);
        titleLabel.setText("Please wait");
        subtitleLabel.setText("Connecting...");
        Async.run(
                () -> userDAO.getAllUsers().isEmpty(),
                noUsers -> {
                    if (noUsers) {
                        titleLabel.setText("Create Manager Account");
                        subtitleLabel.setText("First-time setup");
                        showPane(setupPane);
                    } else {
                        titleLabel.setText("Welcome back");
                        subtitleLabel.setText("Sign in to continue to CARSTORE");
                        showPane(loginPane);
                    }
                },
                error -> {
                    titleLabel.setText("Connection problem");
                    subtitleLabel.setText("Vehicle Sales Management");
                    dbErrorLabel.setText("Cannot connect to the database.\n" + AlertHelper.describe(error));
                    showPane(dbErrorPane);
                });
    }

    private void showPane(Node pane) {
        for (Node node : new Node[]{loginPane, setupPane, dbErrorPane}) {
            boolean show = node == pane;
            node.setVisible(show);
            node.setManaged(show);
        }
    }

    // ---------------- Events ----------------

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (username.isBlank() || password.isEmpty()) {
            loginError.setText("Please enter your username and password.");
            return;
        }
        loginError.setText("");
        loginButton.setDisable(true);

        Async.run(
                () -> authService.login(username, password),
                user -> {
                    loginButton.setDisable(false);
                    if (user == null) {
                        // Generic message: do not reveal which field was wrong.
                        loginError.setText("Invalid username or password.");
                        passwordField.clear();
                    } else {
                        SessionManager.setCurrentUser(user);
                        SceneManager.showShell();
                    }
                },
                error -> {
                    loginButton.setDisable(false);
                    loginError.setText("Cannot reach the database. " + AlertHelper.describe(error));
                });
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleRetry() {
        checkDatabase();
    }

    /** Same logic as Main.firstManager(): validate, hash with BCrypt, save a Manager. */
    @FXML
    private void handleCreateManager() {
        String username = setupUsername.getText();
        String fullName = setupFullName.getText();
        String password = setupPassword.getText();

        if (password.length() < 8 || password.length() > 72) {
            setupError.setText("Password must be 8 to 72 characters.");
            return;
        }
        // The confirm field is only a GUI check. It is never stored.
        if (!password.equals(setupConfirm.getText())) {
            setupError.setText("Passwords do not match.");
            return;
        }
        setupError.setText("");
        createButton.setDisable(true);

        Async.run(
                () -> {
                    if (!userDAO.getAllUsers().isEmpty()) {
                        throw new IllegalStateException("An account already exists. Please log in.");
                    }
                    Manager manager = new Manager(0, username,
                            BCrypt.hashpw(password, BCrypt.gensalt(12)), fullName);
                    userDAO.addUser(manager);
                    return manager.getUserId();
                },
                newId -> {
                    createButton.setDisable(false);
                    setupPassword.clear();
                    setupConfirm.clear();
                    AlertHelper.info("Manager created", "The first Manager account was created. Please log in.");
                    checkDatabase();
                },
                error -> {
                    createButton.setDisable(false);
                    setupError.setText(AlertHelper.describe(error));
                });
    }
}
