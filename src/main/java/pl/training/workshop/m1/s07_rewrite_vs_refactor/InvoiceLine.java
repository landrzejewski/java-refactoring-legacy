package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.math.BigDecimal;

/** Pozycja faktury: wartość netto po rabatach i kategoria VAT. */
public record InvoiceLine(String sku, BigDecimal net, VatCategory category) {
}
