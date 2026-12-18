package pl.training.exercises.m7.ex04_free_shipping_rule.solution;

import java.math.BigDecimal;

/**
 * Jedyne miejsce reguły „darmowa dostawa powyżej 200 zł”. Próg jest wyłączny: przy 200,00 zł dostawa
 * kosztuje 14,99 zł - tak działały wszystkie trzy kopie.
 */
final class FreeShipping {
    private static final BigDecimal THRESHOLD = new BigDecimal("200.00");
    private static final BigDecimal STANDARD_COST = new BigDecimal("14.99");
    private static final BigDecimal FREE = new BigDecimal("0.00");

    private FreeShipping() {
    }

    static BigDecimal costFor(BigDecimal goodsValue) {
        return goodsValue.compareTo(THRESHOLD) > 0 ? FREE : STANDARD_COST;
    }

    static boolean isFree(BigDecimal goodsValue) {
        return costFor(goodsValue).signum() == 0;
    }
}
