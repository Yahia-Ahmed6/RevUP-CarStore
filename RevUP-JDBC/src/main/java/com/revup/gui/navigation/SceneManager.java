package com.revup.gui.navigation;

import com.revup.gui.controller.ShellController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Loads FXML files (FXMLLoader, Lecture 9) and swaps what the window shows.
 * Intro and Login replace the whole scene root; after login the Shell
 * (sidebar + top bar) stays and only its centre content changes.
 */
public class SceneManager {

    private static final String VIEW_PATH = "/com/revup/gui/view/";
    private static Stage stage;
    private static ShellController shell;

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    /** The main window. Custom dialogs use it as their owner and as the area to dim. */
    public static Stage getStage() {
        return stage;
    }

    public static String cssUrl() {
        return SceneManager.class.getResource("/com/revup/gui/css/main.css").toExternalForm();
    }

    /** Loads one FXML file and returns its root node. */
    public static Parent loadView(String name) {
        try {
            return FXMLLoader.load(SceneManager.class.getResource(VIEW_PATH + name + ".fxml"));
        } catch (IOException e) {
            throw new RuntimeException("Cannot load screen " + name + ": " + e.getMessage(), e);
        }
    }

    private static void setRoot(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1280, 800);
            scene.getStylesheets().add(cssUrl());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }

    public static void showIntro() {
        setRoot(loadView("Intro"));
    }

    public static void showLogin() {
        shell = null;
        setRoot(loadView("Login"));
    }

    /** Called after a successful login. */
    public static void showShell() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(VIEW_PATH + "Shell.fxml"));
            Parent root = loader.load();
            shell = loader.getController();
            setRoot(root);
            shell.show("Dashboard");
        } catch (IOException e) {
            throw new RuntimeException("Cannot load Shell: " + e.getMessage(), e);
        }
    }

    /** Switches the content area of the shell, e.g. showScreen("Vehicles"). */
    public static void showScreen(String screenName) {
        if (shell != null) {
            shell.show(screenName);
        }
    }
}
