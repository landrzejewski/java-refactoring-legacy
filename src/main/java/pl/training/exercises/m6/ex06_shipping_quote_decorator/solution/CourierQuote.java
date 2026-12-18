package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;

/** Komponent konkretny: sam kurier, bez usług dodatkowych. */
record CourierQuote() implements Quote {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");

    @Override
    public BigDecimal price() {
        return COURIER_FEE;
    }

    @Override
    public String summary() {
        return "Kurier";
    }

    @Override
    public boolean collectsPayment() {
        return false;
    }
}
