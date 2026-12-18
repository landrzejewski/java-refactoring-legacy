package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Dekorator: pobranie, 2% ceny warstwy wewnętrznej (kurier i ewentualne ubezpieczenie, bez soboty). */
record CashOnDelivery(Quote inner) implements Quote {
    private static final BigDecimal COD_RATE = new BigDecimal("0.02");

    @Override
    public BigDecimal price() {
        BigDecimal base = inner.price();
        return base.add(base.multiply(COD_RATE).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public String summary() {
        return inner.summary() + " + pobranie";
    }

    @Override
    public boolean collectsPayment() {
        return true;
    }
}
