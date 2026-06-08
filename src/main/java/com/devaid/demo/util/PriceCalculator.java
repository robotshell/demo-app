package com.devaid.demo.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceCalculator {

    private static final double DEFAULT_TAX_RATE = 0.21;
    private static final double BULK_DISCOUNT_THRESHOLD = 10;
    private static final double BULK_DISCOUNT_RATE = 0.05;
    private static final double LOYALTY_DISCOUNT_RATE = 0.10;

    private PriceCalculator() {}

    public static double calculateSubtotal(double unitPrice, int quantity) {
        if (unitPrice < 0) throw new IllegalArgumentException("El precio no puede ser negativo");
        if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        return round(unitPrice * quantity);
    }

    public static double applyBulkDiscount(double subtotal, int quantity) {
        if (quantity >= BULK_DISCOUNT_THRESHOLD) {
            return round(subtotal * (1 - BULK_DISCOUNT_RATE));
        }
        return subtotal;
    }

    public static double applyLoyaltyDiscount(double subtotal, boolean isLoyaltyMember) {
        if (isLoyaltyMember) {
            return round(subtotal * (1 - LOYALTY_DISCOUNT_RATE));
        }
        return subtotal;
    }

    public static double addTax(double subtotal) {
        return addTax(subtotal, DEFAULT_TAX_RATE);
    }

    public static double addTax(double subtotal, double taxRate) {
        if (taxRate < 0 || taxRate > 1) {
            throw new IllegalArgumentException("La tasa impositiva debe estar entre 0 y 1");
        }
        return round(subtotal * (1 + taxRate));
    }

    public static double calculateTotal(double unitPrice, int quantity, boolean loyaltyMember) {
        double subtotal = calculateSubtotal(unitPrice, quantity);
        subtotal = applyBulkDiscount(subtotal, quantity);
        subtotal = applyLoyaltyDiscount(subtotal, loyaltyMember);
        return addTax(subtotal);
    }

    private static double round(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
