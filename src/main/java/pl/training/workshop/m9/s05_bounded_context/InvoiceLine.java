package pl.training.workshop.m9.s05_bounded_context;

import java.math.BigDecimal;

/** Pozycja faktury w postaci, którą widzi klient księgowości. Stawka jako ułamek, np. {@code 0.05}. */
public record InvoiceLine(String sku, String name, BigDecimal taxRate, int quantity,
                          BigDecimal net, BigDecimal vat, String revenueAccount) {
}
