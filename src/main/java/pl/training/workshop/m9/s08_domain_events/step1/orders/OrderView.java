package pl.training.workshop.m9.s08_domain_events.step1.orders;

import java.math.BigDecimal;

/** Dane zamówienia udostępniane innym modułom. */
public record OrderView(String orderId, String customerId, BigDecimal total, String status) {
}
