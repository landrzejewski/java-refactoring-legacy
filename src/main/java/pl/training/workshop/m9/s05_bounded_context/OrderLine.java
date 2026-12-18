package pl.training.workshop.m9.s05_bounded_context;

import java.math.BigDecimal;

/** Pozycja zamówienia przekazywana do księgowości: cena netto, którą zapłacił klient (nie cena katalogowa). */
public record OrderLine(String sku, int quantity, BigDecimal unitNet) {
}
