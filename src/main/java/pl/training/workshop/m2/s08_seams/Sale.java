package pl.training.workshop.m2.s08_seams;

import java.math.BigDecimal;

/** Transakcja sprzedaży z jednego dnia. Nie zmieniaj. */
public record Sale(String product, BigDecimal amount) {
}
