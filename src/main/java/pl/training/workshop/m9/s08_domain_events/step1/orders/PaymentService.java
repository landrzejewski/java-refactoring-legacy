package pl.training.workshop.m9.s08_domain_events.step1.orders;

import java.time.Clock;
import java.time.Instant;

import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.step1.events.DomainEvents;

/**
 * Krok 1: płatność publikuje fakt {@link OrderPaid} i nie wie, kto go odbiera. Nowy odbiorca nie wymaga zmian
 * tutaj, a cykl z lojalnością znika. Dostarczanie jest jeszcze synchroniczne, więc wyjątek odbiorcy nadal
 * przerywa {@code pay()}.
 */
public class PaymentService {
    private final Orders orders;
    private final PaymentGateway gateway;
    private final DomainEvents events;
    private final Clock clock;

    public PaymentService(Orders orders, PaymentGateway gateway, DomainEvents events, Clock clock) {
        this.orders = orders;
        this.gateway = gateway;
        this.events = events;
        this.clock = clock;
    }

    public void pay(String orderId) {
        OrderView order = orders.find(orderId);
        gateway.charge(orderId, order.total());
        Instant paidAt = clock.instant();
        orders.markPaid(orderId, paidAt);
        events.publish(new OrderPaid(orderId, order.customerId(), order.total(), paidAt));
    }
}
