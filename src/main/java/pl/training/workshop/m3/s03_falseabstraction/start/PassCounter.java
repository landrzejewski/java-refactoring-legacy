package pl.training.workshop.m3.s03_falseabstraction.start;

import java.math.BigDecimal;

/**
 * Kasa karnetów: cena karnetu na podaną liczbę wejść. Do wspólnej {@link Pricing} podaje format,
 * poranek i okulary "na wszelki wypadek", choć karnet nie zależy od żadnego z nich.
 */
public final class PassCounter {
    private final Pricing pricing = new Pricing();

    public BigDecimal pass(int entries) {
        return pricing.price("2D", entries, true, false, true); // co znaczą te trzy flagi? bez Pricing nie wiadomo
    }
}
