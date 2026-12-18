package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;

/** Dekorator: dostawa w sobotę, +12.00. Warstwa zewnętrzna, bo w starym kodzie naliczana na końcu. */
record SaturdayDelivery(Quote inner) implements Quote {
    private static final BigDecimal SATURDAY_FEE = new BigDecimal("12.00");

    @Override
    public BigDecimal price() {
        return inner.price().add(SATURDAY_FEE);
    }

    @Override
    public String summary() {
        return inner.summary() + " + sobota";
    }

    @Override
    public boolean collectsPayment() {
        return inner.collectsPayment();
    }
}
