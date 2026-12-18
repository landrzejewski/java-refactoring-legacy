package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;

/** Zapisane zamówienie. Nie zmieniaj. */
public record Order(OrderId id, String email, BigDecimal total) {
}
