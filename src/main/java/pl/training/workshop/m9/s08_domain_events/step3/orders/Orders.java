package pl.training.workshop.m9.s08_domain_events.step3.orders;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.step3.events.Outbox;

/** Moduł zamówień: właściciel tabeli {@code orders}. */
public class Orders {
    private final Database db;
    private final Outbox outbox;
    private final Clock clock;

    public Orders(Database db, Outbox outbox, Clock clock) {
        this.db = db;
        this.outbox = outbox;
        this.clock = clock;
    }

    public void place(String orderId, String customerId, BigDecimal total) {
        db.inTransaction("orders.place",
                () -> db.table("orders").put(orderId, new OrderRow(orderId, customerId, total, "NEW", null)));
    }

    public OrderView find(String orderId) {
        OrderRow row = row(orderId);
        return new OrderView(row.orderId(), row.customerId(), row.total(), row.status());
    }

    void markPaid(String orderId, Instant paidAt) {
        db.inTransaction("orders.markPaid", () -> db.table("orders").put(orderId, row(orderId).withStatus("PAID", paidAt)));
    }

    public void ship(String orderId) {
        OrderRow row = row(orderId);
        if (!row.status().equals("PAID")) {
            throw new IllegalStateException("cannot ship order " + orderId + " in state " + row.status());
        }
        db.inTransaction("orders.ship", () -> {
            db.table("orders").put(orderId, row.withStatus("SHIPPED", row.paidAt()));
            outbox.add(new OrderShipped(orderId, row.customerId(), clock.instant()));
        });
    }

    private OrderRow row(String orderId) {
        OrderRow row = (OrderRow) db.table("orders").get(orderId);
        if (row == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return row;
    }
}
