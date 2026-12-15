package com.revup.model;
import java.math.BigDecimal;

public enum CustomerCategory {
    REGULAR("0.00"),
    SILVER("0.03"),
    GOLD("0.05"),
    VIP("0.10");

    private final BigDecimal discountRate;

    CustomerCategory(String rate) {
        this.discountRate = new BigDecimal(rate);
    }

    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    public static CustomerCategory fromTotalPurchases(BigDecimal totalPurchases) {

        if (totalPurchases == null || totalPurchases.signum() < 0) {
            throw new IllegalArgumentException(
                    "Total purchases cannot be null or negative"
            );
        }

        if (totalPurchases.compareTo(new BigDecimal("3000000")) >= 0) {
            return VIP;
        }
        if (totalPurchases.compareTo(new BigDecimal("1500000")) >= 0) {
            return GOLD;
        }
        if (totalPurchases.compareTo(new BigDecimal("500000")) >= 0) {
            return SILVER;
        }
        return REGULAR;
    }
}
