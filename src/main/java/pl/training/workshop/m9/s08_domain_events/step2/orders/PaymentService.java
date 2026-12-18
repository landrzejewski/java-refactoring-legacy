package pl.training.workshop.m9.s08_domain_events.step2.orders;

import java.time.Clock;
import java.time.Instant;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.step2.events.Outbox;

/**
 * Krok 2: zmiana statusu i zdarzenie {@link OrderPaid} w skrzynce nadawczej zapisują się w jednej transakcji.
 * Awaria zapisu nie zostawi ani opłaconego zamówienia bez zdarzenia, ani zdarzenia bez opłaconego zamówienia.
 */
public class PaymentService {
    private final Database db;
    private final Orders orders;
    private final PaymentGateway gateway;
    private final Outbox outbox;
    private final Clock clock;

    public PaymentService(Database db, Orders orders, PaymentGateway gateway, Outbox outbox, Clock clock) {
        this.db = db;
        this.orders = orders;
        this.gateway = gateway;
        this.outbox = outbox;
        this.clock = clock;
    }

    public void pay(String orderId) {
        OrderView order = orders.find(orderId);
        gateway.charge(orderId, order.total());
        Instant paidAt = clock.instant();
        db.inTransaction("orders.markPaid", () -> {
            orders.markPaid(orderId, paidAt);
            outbox.add(new OrderPaid(orderId, order.customerId(), order.total(), paidAt));
        });
    }
}
