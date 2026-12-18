package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

/** Stawki VAT używane w sklepie. Typ wspólny dla wariantów sceny. */
public enum VatRate {
    STANDARD("0.23"), REDUCED("0.08"), SUPER_REDUCED("0.05");

    private final BigDecimal rate;

    VatRate(String rate) {
        this.rate = new BigDecimal(rate);
    }

    public BigDecimal rate() {
        return rate;
    }
}
