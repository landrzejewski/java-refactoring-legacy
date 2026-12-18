package pl.training.exercises.m1.ex03_free_shipping_debt.solution;

import java.math.BigDecimal;

/** Jedyne miejsce progu darmowej dostawy. Próg obejmuje 200,00 zł włącznie. */
public final class FreeShippingThreshold {
    static final BigDecimal THRESHOLD = new BigDecimal("200.00");

    private FreeShippingThreshold() {
    }

    public static boolean qualifies(BigDecimal goods) {
        return goods.compareTo(THRESHOLD) >= 0;
    }

    public static BigDecimal missing(BigDecimal goods) {
        return THRESHOLD.subtract(goods);
    }
}
