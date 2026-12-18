package pl.training.workshop.m1.s03_debt_register.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Docelowo jedyne miejsce reguły rabatu stałego klienta: 5% od 10 opłaconych zamówień.
 * Wyodrębnione z {@code CartSummary} (Extract Function); kolejne kopie przechodzą tu po jednej na krok.
 */
public final class LoyaltyDiscount {
    static final int THRESHOLD = 10;
    static final BigDecimal RATE = new BigDecimal("0.05");

    private LoyaltyDiscount() {
    }

    public static boolean qualifies(int paidOrders) {
        return paidOrders >= THRESHOLD;
    }

    /** Kwota rabatu zaokrąglona do grosza (HALF_UP). */
    public static BigDecimal amount(BigDecimal goods) {
        return goods.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public static int ordersMissing(int paidOrders) {
        return THRESHOLD - paidOrders;
    }
}
