package pl.training.workshop.m9.s08_domain_events.step1.orders;

import java.time.Instant;

/** Zdarzenie dziedzinowe: zamówienie zostało wysłane. */
public record OrderShipped(String orderId, String customerId, Instant shippedAt) {
}
