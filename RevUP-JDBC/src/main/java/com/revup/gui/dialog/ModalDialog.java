package com.revup.gui.dialog;

import com.revup.gui.navigation.SceneManager;
import javafx.application.ConditionalFeature;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * The one popup used by the whole application (replaces the standard JavaFX Alert/Dialog).
 *
 *  - A TRANSPARENT stage is placed exactly over the main window, so the dark
 *    semi-transparent overlay dims the application behind it (Modality.APPLICATION_MODAL
 *    also blocks clicks on the main window).
 *  - In the centre sits a rounded dark card: header (title + close button), body, footer buttons.
 *  - If the platform cannot draw transparent windows, an undecorated dark window is used instead.
 *
 * Usage:  ModalDialog m = new ModalDialog("Title", Kind.FORM, 800);
 *         m.getBody().getChildren().add(...);  m.addButton(...);  m.showAndWait();
 */
public class ModalDialog {

    /** The kind decides the icon in the header and the accent colour. */
    public enum Kind { FORM, INFO, SUCCESS, WARNING, ERROR, CONFIRM }

    private final Stage stage = new Stage();
    private final VBox body = new VBox(18);
    private final HBox footer = new HBox(12);
    private Node focusNode;

    public ModalDialog(String title, Kind kind, double width) {
        Stage owner = SceneManager.getStage();
        boolean transparent = Platform.isSupported(ConditionalFeature.TRANSPARENT_WINDOW);

        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(transparent ? StageStyle.TRANSPARENT : StageStyle.UNDECORATED);
        stage.setTitle(title);

        // ---------- header: [icon] title ........ [x]
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        if (kind != Kind.FORM) {
            Label icon = new Label(glyph(kind));
            icon.getStyleClass().addAll("modal-icon", "modal-icon-" + kind.name().toLowerCase());
            header.getChildren().add(icon);
        }
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("modal-title");
        titleLabel.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button closeButton = new Button("\u2715");
        closeButton.getStyleClass().add("modal-close");
        closeButton.setFocusTraversable(false);
        closeButton.setOnAction(event -> close());
        header.getChildren().addAll(titleLabel, spacer, closeButton);

        // ---------- body (scrolls only if the window is too small for the content)
        body.getStyleClass().add("modal-body");
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setFocusTraversable(false);
        scroll.getStyleClass().add("modal-scroll");
        scroll.prefViewportHeightProperty().bind(body.heightProperty());
        VBox.setVgrow(scroll, Priority.SOMETIMES);

        // ---------- footer buttons (right aligned)
        footer.setAlignment(Pos.CENTER_RIGHT);

        // ---------- the card
        VBox card = new VBox(header, scroll, footer);
        card.getStyleClass().add("modal-card");
        if (kind == Kind.ERROR) {
            card.getStyleClass().add("modal-error");
        }
        card.setPrefWidth(width);
        card.setMaxWidth(Region.USE_PREF_SIZE);    // never wider than width (or the window)
        card.setMaxHeight(Region.USE_PREF_SIZE);   // never taller than its content (or the window)

        // ---------- dark overlay that fills the whole scene
        StackPane overlay = new StackPane(card);
        overlay.getStyleClass().add("modal-overlay");
        overlay.setPadding(new Insets(28));
        StackPane.setAlignment(card, Pos.CENTER);

        double w = owner != null ? owner.getWidth() : 1280;
        double h = owner != null ? owner.getHeight() : 800;
        Scene scene = new Scene(overlay, w, h, transparent ? Color.TRANSPARENT : Color.web("#050507"));
        scene.getStylesheets().add(SceneManager.cssUrl());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                close();
                event.consume();
            }
        });
        stage.setScene(scene);
        if (owner != null) {
            stage.setX(owner.getX());
            stage.setY(owner.getY());
        }
        stage.setOnShown(event -> {
            if (focusNode != null) {
                Platform.runLater(focusNode::requestFocus);
            }
        });
    }

    private static String glyph(Kind kind) {
        return switch (kind) {
            case INFO -> "i";
            case SUCCESS -> "\u2713";
            case CONFIRM -> "?";
            default -> "!";
        };
    }

    // ------------------------------------------------------------------ API

    public VBox getBody() {
        return body;
    }

    public Stage getStage() {
        return stage;
    }

    /** Which control gets the keyboard focus when the dialog opens. */
    public void focusOnShow(Node node) {
        focusNode = node;
    }

    /** Adds a footer button. styleClass: "modal-btn-primary" or "modal-btn-cancel". */
    public Button addButton(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(event -> action.run());
        footer.getChildren().add(button);
        return button;
    }

    public void close() {
        stage.close();
    }

    /** Blocks until the dialog is closed (same idea as Alert.showAndWait()). */
    public void showAndWait() {
        stage.showAndWait();
    }

    // ------------------------------------------------------- shared building blocks

    /** A light-grey label above an input. */
    public static VBox field(String label, Node input) {
        Label text = new Label(label);
        text.getStyleClass().add("modal-field-label");
        if (input instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return new VBox(7, text, input);
    }

    /** A grid with 12 equal columns, so rows can use 2, 3 or 4 fields (via column spans). */
    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        for (int i = 0; i < 12; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 12);
            grid.getColumnConstraints().add(column);
        }
        return grid;
    }

    public static void place(GridPane grid, Node node, int column, int row, int span) {
        grid.add(node, column, row, span, 1);
    }

    /** Red banner for validation messages. Hidden while there is no message. */
    public static Label errorBanner() {
        Label banner = new Label();
        banner.getStyleClass().add("modal-banner-error");
        banner.setWrapText(true);
        banner.setMaxWidth(Double.MAX_VALUE);
        banner.setVisible(false);
        banner.setManaged(false);
        return banner;
    }

    public static void setBanner(Label banner, String message) {
        boolean show = message != null && !message.isBlank();
        banner.setText(show ? message : "");
        banner.setVisible(show);
        banner.setManaged(show);
    }

    /** Message text used by alerts (wrapped, large, easy to read). */
    public static Label message(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("modal-message");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("modal-section");
        return label;
    }

    /** Small dark tile: grey key above a white value (used for specs and receipts). */
    public static VBox tile(String key, String value) {
        return tile(key, value, null);
    }

    public static VBox tile(String key, String value, String valueStyleClass) {
        Label keyLabel = new Label(key);
        keyLabel.getStyleClass().add("detail-key");
        Label valueLabel = new Label(value == null ? "" : value);
        valueLabel.getStyleClass().add("detail-value");
        valueLabel.setWrapText(true);
        if (valueStyleClass != null) {
            valueLabel.getStyleClass().add(valueStyleClass);
        }
        VBox tile = new VBox(5, keyLabel, valueLabel);
        tile.getStyleClass().add("detail-cell");
        tile.setMaxWidth(Double.MAX_VALUE);
        return tile;
    }

    /** Lays tiles out in a clean 2-column grid. */
    public static GridPane detailGrid(Node... tiles) {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
        for (int i = 0; i < tiles.length; i++) {
            grid.add(tiles[i], i % 2, i / 2);
        }
        return grid;
    }
}
