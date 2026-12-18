package pl.training.workshop.m9.s08_domain_events.step2.orders;

import java.time.Instant;

import pl.training.workshop.m9.s08_domain_events.step2.events.DomainEvent;

/** Zdarzenie dziedzinowe: zamówienie zostało wysłane. */
public record OrderShipped(String orderId, String customerId, Instant shippedAt) implements DomainEvent {
    @Override
    public String eventId() {
        return "OrderShipped/" + orderId;
    }
}
