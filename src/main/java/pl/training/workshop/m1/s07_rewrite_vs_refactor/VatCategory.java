package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.math.BigDecimal;

/** Kategoria VAT pozycji. Stary kod zapisuje ją jako liczbę: 1 = 23%, 2 = 5%. */
public enum VatCategory {
    STANDARD(1, new BigDecimal("0.23")),
    REDUCED(2, new BigDecimal("0.05"));

    private final int legacyCode;
    private final BigDecimal rate;

    VatCategory(int legacyCode, BigDecimal rate) {
        this.legacyCode = legacyCode;
        this.rate = rate;
    }

    public int legacyCode() {
        return legacyCode;
    }

    public BigDecimal rate() {
        return rate;
    }
}
