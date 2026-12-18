package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Dekorator: ubezpieczenie, 1% wartości paczki. Własna dana: wartość paczki. */
record Insured(Quote inner, BigDecimal parcelValue) implements Quote {
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.01");

    @Override
    public BigDecimal price() {
        return inner.price().add(parcelValue.multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public String summary() {
        return inner.summary() + " + ubezpieczenie";
    }

    @Override
    public boolean collectsPayment() {
        return inner.collectsPayment();
    }
}
