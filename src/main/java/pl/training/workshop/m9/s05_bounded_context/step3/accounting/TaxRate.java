package pl.training.workshop.m9.s05_bounded_context.step3.accounting;

import java.math.BigDecimal;

/** Stawka VAT w języku księgowości. Księgowość mówi o stawkach, a nie o kategoriach katalogu. */
public enum TaxRate {
    REDUCED_5("0.05"),
    REDUCED_8("0.08"),
    STANDARD_23("0.23");

    private final BigDecimal rate;

    TaxRate(String rate) {
        this.rate = new BigDecimal(rate);
    }

    public BigDecimal rate() {
        return rate;
    }
}
