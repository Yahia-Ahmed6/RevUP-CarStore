package com.revup.gui.dialog;

import com.revup.gui.util.Fmt;
import com.revup.model.Customer;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Add / Edit customer popup. Only name, phone and email are editable.
 * Total purchases, category and discount are calculated by the backend and shown read-only.
 */
public class CustomerDialog {

    /** @return a validated Customer object (new, or a copy of the edited one). */
    public static Optional<Customer> show(Customer existing) {
        boolean editing = existing != null;
        ModalDialog modal = new ModalDialog(
                editing ? "Edit Customer #" + existing.getCustomerId() : "Add New Customer",
                ModalDialog.Kind.FORM, 720);

        TextField name = new TextField();
        name.setPromptText("e.g. Ahmed Hassan");
        TextField phone = new TextField();
        phone.setPromptText("11 digits");
        TextField email = new TextField();
        email.setPromptText("name@example.com");

        GridPane grid = ModalDialog.formGrid();
        ModalDialog.place(grid, ModalDialog.field("Full Name", name), 0, 0, 12);
        ModalDialog.place(grid, ModalDialog.field("Phone", phone), 0, 1, 6);
        ModalDialog.place(grid, ModalDialog.field("Email", email), 6, 1, 6);

        Label banner = ModalDialog.errorBanner();
        modal.getBody().getChildren().add(grid);

        if (editing) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
            email.setText(existing.getEmail());

            String rate = existing.getDiscountRate()
                    .multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
            HBox stats = new HBox(14,
                    ModalDialog.tile("Total Purchases", Fmt.money(existing.getTotalPurchases())),
                    ModalDialog.tile("Category", existing.getCategory().name()),
                    ModalDialog.tile("Discount Rate", rate));
            for (var tile : stats.getChildren()) {
                HBox.setHgrow(tile, Priority.ALWAYS);
            }
            VBox statsBox = new VBox(8, ModalDialog.sectionTitle("Loyalty (calculated automatically)"), stats);
            modal.getBody().getChildren().add(statsBox);
        }
        modal.getBody().getChildren().add(banner);

        Customer[] built = new Customer[1];
        modal.addButton("Cancel", "modal-btn-cancel", modal::close);
        modal.addButton(editing ? "Save Changes" : "Add Customer", "modal-btn-primary", () -> {
            try {
                // The Customer constructor/setters validate name, phone and email.
                if (editing) {
                    built[0] = new Customer(existing.getCustomerId(), name.getText(), phone.getText(),
                            email.getText(), existing.getTotalPurchases());
                } else {
                    built[0] = new Customer(0, name.getText(), phone.getText(), email.getText(), BigDecimal.ZERO);
                }
                modal.close();
            } catch (IllegalArgumentException e) {
                ModalDialog.setBanner(banner, e.getMessage());
            }
        }).setDefaultButton(true);

        modal.focusOnShow(name);
        modal.showAndWait();
        return Optional.ofNullable(built[0]);
    }
}
