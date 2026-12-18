package pl.training.exercises.m9.ex09_notifications_module.solution.orders;

import java.math.BigDecimal;

/** Zdarzenie modułu zamówień: zamówienie opłacone. */
public record OrderPaid(String orderId, String customerId, BigDecimal total) {
}
