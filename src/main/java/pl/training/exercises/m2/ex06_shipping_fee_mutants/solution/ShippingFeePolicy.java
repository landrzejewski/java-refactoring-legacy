package pl.training.exercises.m2.ex06_shipping_fee_mutants.solution;

import java.math.BigDecimal;

import pl.training.exercises.m2.ex06_shipping_fee_mutants.ShippingFees;

/**
 * Rozwiązanie: Decompose Conditional i stałe. Refaktoryzację zabezpieczają przypadki z {@code ShippingFeeCases.FULL},
 * które zabijają wszystkie pięć nierównoważnych mutantów.
 */
public class ShippingFeePolicy implements ShippingFees {
    private static final BigDecimal FREE_FROM = new BigDecimal("200.00");
    private static final BigDecimal FREE = new BigDecimal("0.00");
    private static final double LIGHT_MAX_KG = 5;
    private static final double MEDIUM_MAX_KG = 20;
    private static final BigDecimal LIGHT = new BigDecimal("14.99");
    private static final BigDecimal MEDIUM = new BigDecimal("24.99");
    private static final BigDecimal HEAVY = new BigDecimal("49.99");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingFeePolicy() {
    }

    @Override
    public BigDecimal fee(BigDecimal orderValue, double weightKg) {
        return qualifiesForFreeShipping(orderValue) ? FREE : byWeight(weightKg);
    }

    private static boolean qualifiesForFreeShipping(BigDecimal orderValue) {
        return orderValue.compareTo(FREE_FROM) >= 0;
    }

    private static BigDecimal byWeight(double weightKg) {
        if (weightKg <= LIGHT_MAX_KG) {
            return LIGHT;
        }
        return weightKg <= MEDIUM_MAX_KG ? MEDIUM : HEAVY;
    }
}
