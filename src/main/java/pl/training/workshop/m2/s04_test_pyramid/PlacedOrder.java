package pl.training.workshop.m2.s04_test_pyramid;

import java.math.BigDecimal;

/** Złożone zamówienie zapisywane w pliku {@code orders.csv}. Nie zmieniaj. */
public record PlacedOrder(String id, String email, BigDecimal total) {
}
