package pl.training.workshop.m9.s06_table_ownership.step2.orders;

import java.math.BigDecimal;

/**
 * Model opublikowany modułu zamówień: niezmienny rekord dla innych modułów (slajdy 9.3 i 9.6).
 * Odwołuje się do klienta tylko przez identyfikator.
 */
public record OrderSummary(String orderId, String customerId, BigDecimal total, OrderStatus status) {
}
