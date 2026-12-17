package pl.training.exercises.m6.ex01_shipping.solution;

import java.math.BigDecimal;

/** Cennik kurierski: cena za pierwszy kilogram i dopłata za każdy rozpoczęty kolejny kilogram. */
record PerStartedKilogram(BigDecimal firstKilogram, BigDecimal nextKilogram) implements Tariff {

    private static final int GRAMS_PER_KILOGRAM = 1000;

    @Override
    public BigDecimal priceFor(int grams) {
        int nextKilograms = Math.max(0, Math.ceilDiv(grams - GRAMS_PER_KILOGRAM, GRAMS_PER_KILOGRAM));
        return firstKilogram.add(nextKilogram.multiply(BigDecimal.valueOf(nextKilograms)));
    }
}
