package com.revup.gui.util;

import java.math.BigDecimal;
import java.util.Locale;

/** Formatting helpers. Money stays BigDecimal; it is only converted to text for display. */
public final class Fmt {

    private Fmt() {}

    public static String money(BigDecimal value) {
        if (value == null) {
            return "";
        }
        return String.format(Locale.US, "%,.2f", value);
    }
}
