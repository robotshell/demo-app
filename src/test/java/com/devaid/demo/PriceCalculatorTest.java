package com.devaid.demo;

import com.devaid.demo.util.PriceCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriceCalculatorTest {

    @Test
    void calculateSubtotal_basic() {
        assertEquals(100.00, PriceCalculator.calculateSubtotal(25.0, 4), 0.001);
    }

    @Test
    void calculateSubtotal_negativePrice_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PriceCalculator.calculateSubtotal(-1.0, 2));
    }

    @Test
    void applyBulkDiscount_below10units_noDiscount() {
        double result = PriceCalculator.applyBulkDiscount(100.0, 5);
        assertEquals(100.0, result, 0.001);
    }

    @Test
    void applyBulkDiscount_10orMore_applies5percent() {
        double result = PriceCalculator.applyBulkDiscount(100.0, 10);
        assertEquals(95.0, result, 0.001);
    }

    @Test
    void applyLoyaltyDiscount_member_applies10percent() {
        double result = PriceCalculator.applyLoyaltyDiscount(100.0, true);
        assertEquals(90.0, result, 0.001);
    }

    @Test
    void applyLoyaltyDiscount_nonMember_noDiscount() {
        double result = PriceCalculator.applyLoyaltyDiscount(100.0, false);
        assertEquals(100.0, result, 0.001);
    }

    @Test
    void addTax_defaultRate_adds21percent() {
        double result = PriceCalculator.addTax(100.0);
        assertEquals(121.0, result, 0.001);
    }

    @Test
    void addTax_invalidRate_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PriceCalculator.addTax(100.0, 1.5));
    }

    @Test
    void calculateTotal_withAllDiscounts() {
        // 10 units * 10.0 = 100 -> bulk -5% = 95 -> loyalty -10% = 85.5 -> tax +21% = 103.46
        double result = PriceCalculator.calculateTotal(10.0, 10, true);
        assertEquals(103.46, result, 0.01);
    }
}
