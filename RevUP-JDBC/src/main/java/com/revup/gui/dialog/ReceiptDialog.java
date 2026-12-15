package com.revup.gui.dialog;

import com.revup.gui.util.Fmt;
import com.revup.gui.util.VehicleInfo;
import com.revup.model.Sale;
import javafx.geometry.HPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shows a sale (receipt after a sale, or details from the history).
 * Every value comes from the Sale object (stored prices).
 * Nothing is recalculated with the customer's current category.
 */
public class ReceiptDialog {

    public static void show(Sale sale, String title) {
        boolean receipt = title.contains("Receipt");
        ModalDialog modal = new ModalDialog(title + " #" + sale.getSaleId(),
                receipt ? ModalDialog.Kind.SUCCESS : ModalDialog.Kind.INFO, 760);

        GridPane details = ModalDialog.detailGrid(
                ModalDialog.tile("Sale ID", String.valueOf(sale.getSaleId())),
                ModalDialog.tile("Date", sale.getSaleDate().toString()),
                ModalDialog.tile("Customer", sale.getCustomer().getName()),
                ModalDialog.tile("Vehicle", VehicleInfo.name(sale.getVehicle())),
                ModalDialog.tile("Employee", sale.getEmployee().getFullName()),
                ModalDialog.tile("Discount Rate", percent(sale)));

        // totals panel
        GridPane totals = new GridPane();
        totals.getStyleClass().add("receipt-panel");
        totals.setVgap(12);
        ColumnConstraints left = new ColumnConstraints();
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setHalignment(HPos.RIGHT);
        totals.getColumnConstraints().addAll(left, right);

        addTotalRow(totals, 0, "Original Price", Fmt.money(sale.getOriginalPrice()), false);
        addTotalRow(totals, 1, "Discount", "- " + Fmt.money(sale.getDiscountAmount()), false);
        addTotalRow(totals, 2, "Final Price", Fmt.money(sale.getFinalPrice()), true);

        modal.getBody().getChildren().addAll(details, totals);
        modal.addButton("Close", "modal-btn-primary", modal::close).setDefaultButton(true);
        modal.showAndWait();
    }

    private static void addTotalRow(GridPane grid, int row, String label, String value, boolean highlight) {
        Label name = new Label(label);
        name.getStyleClass().add(highlight ? "receipt-line-strong" : "receipt-line");
        Label amount = new Label(value);
        amount.getStyleClass().add(highlight ? "receipt-total" : "receipt-line");
        grid.add(name, 0, row);
        grid.add(amount, 1, row);
    }

    /** Discount percentage derived from the STORED amounts of this sale. */
    private static String percent(Sale sale) {
        BigDecimal original = sale.getOriginalPrice();
        if (original.signum() == 0) {
            return "0%";
        }
        BigDecimal rate = sale.getDiscountAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(original, 2, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return rate.toPlainString() + "%";
    }
}
