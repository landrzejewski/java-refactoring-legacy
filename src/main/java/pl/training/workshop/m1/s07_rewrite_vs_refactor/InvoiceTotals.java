package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.math.BigDecimal;

/** Sumy faktury. */
public record InvoiceTotals(BigDecimal net, BigDecimal vat, BigDecimal gross) {
}
