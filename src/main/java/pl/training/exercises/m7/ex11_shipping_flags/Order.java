package pl.training.exercises.m7.ex11_shipping_flags;

import java.math.BigDecimal;

/** Zamówienie do wysyłki: numer i wartość towaru. Nie zmieniaj. */
public record Order(String id, BigDecimal value) {
}
