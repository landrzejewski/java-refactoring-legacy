package pl.training.workshop.m9.s08_domain_events.step4.orders;

import java.math.BigDecimal;
import java.time.Instant;

/** Wiersz tabeli {@code orders}. */
record OrderRow(String orderId, String customerId, BigDecimal total, String status, Instant paidAt) {
    OrderRow withStatus(String newStatus, Instant at) {
        return new OrderRow(orderId, customerId, total, newStatus, at);
    }
}
