package pl.training.workshop.m6.s06_decorator.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Dekorator: ubezpieczenie. Procent od ceny opakowanej pozycji, czyli razem z pakowaniem, jeśli jest. */
record Insured(Item inner) implements Item {
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.02");

    @Override
    public String sku() {
        return inner.sku();
    }

    @Override
    public BigDecimal price() {
        BigDecimal base = inner.price();
        return base.add(base.multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public String description() {
        return inner.description() + " + ubezpieczenie";
    }

    @Override
    public boolean requiresWrapping() {
        return inner.requiresWrapping();
    }
}
