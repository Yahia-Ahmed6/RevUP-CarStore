package com.revup.gui.util;

import com.revup.gui.dialog.ModalDialog;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Message popups for the whole application. The method names are the same as before
 * (info / error / errorFrom / confirm), but they now open the custom ModalDialog
 * (dimmed backdrop + dark rounded card) instead of the standard JavaFX Alert.
 */
public final class AlertHelper {

    private AlertHelper() {}

    /** Information or success message (green accent). */
    public static void info(String title, String message) {
        ModalDialog.Kind kind = isSuccessTitle(title) ? ModalDialog.Kind.SUCCESS : ModalDialog.Kind.INFO;
        ModalDialog modal = new ModalDialog(title, kind, 600);
        modal.getBody().getChildren().add(ModalDialog.message(message));
        modal.addButton("OK", "modal-btn-primary", modal::close).setDefaultButton(true);
        modal.showAndWait();
    }

    /** Error message (red accent). Long messages wrap and stay readable. */
    public static void error(String message) {
        ModalDialog modal = new ModalDialog("Something went wrong", ModalDialog.Kind.ERROR, 640);
        modal.getBody().getChildren().add(ModalDialog.message(message));
        modal.addButton("OK", "modal-btn-primary", modal::close).setDefaultButton(true);
        modal.showAndWait();
    }

    /** Shows an understandable message for any exception thrown by the backend. */
    public static void errorFrom(Throwable t) {
        error(describe(t));
    }

    public static String describe(Throwable t) {
        String message = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        if (t instanceof SecurityException) {
            return "Permission denied: " + message;
        }
        if (t instanceof IllegalArgumentException) {
            return message;
        }
        if (t instanceof SQLException) {
            return "Database error: " + message;
        }
        return message;
    }

    /** Yes/No question. Returns true only when the user presses Confirm. */
    public static boolean confirm(String title, String message) {
        boolean[] confirmed = new boolean[1];
        ModalDialog modal = new ModalDialog(title, ModalDialog.Kind.CONFIRM, 600);
        modal.getBody().getChildren().add(ModalDialog.message(message));
        modal.addButton("Cancel", "modal-btn-cancel", modal::close);
        modal.addButton("Confirm", "modal-btn-primary", () -> {
            confirmed[0] = true;
            modal.close();
        }).setDefaultButton(true);
        modal.showAndWait();
        return confirmed[0];
    }

    /** One text field popup (replaces TextInputDialog). Empty Optional = cancelled. */
    public static Optional<String> prompt(String title, String fieldLabel, String initialValue) {
        String[] result = new String[1];
        ModalDialog modal = new ModalDialog(title, ModalDialog.Kind.FORM, 640);

        TextField input = new TextField(initialValue == null ? "" : initialValue);
        modal.getBody().getChildren().add(ModalDialog.field(fieldLabel, input));
        modal.focusOnShow(input);

        modal.addButton("Cancel", "modal-btn-cancel", modal::close);
        var saveButton = modal.addButton("Save", "modal-btn-primary", () -> {
            result[0] = input.getText();
            modal.close();
        });
        saveButton.setDefaultButton(true);

        modal.showAndWait();
        return Optional.ofNullable(result[0]);
    }

    // Titles like "Vehicle added" or "User deleted" get the green check icon.
    private static boolean isSuccessTitle(String title) {
        String t = title.toLowerCase();
        return t.contains("added") || t.contains("updated") || t.contains("deleted")
                || t.contains("registered") || t.contains("created");
    }
}
