package pl.training.workshop.m9.s08_domain_events.step4.shipping;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.step4.events.Inbox;
import pl.training.workshop.m9.s08_domain_events.step4.orders.OrderPaid;

/** Moduł wysyłki: właściciel tabeli {@code shipments}. */
public class Shipping {
    private final Database db;
    private final Inbox inbox;

    public Shipping(Database db, Inbox inbox) {
        this.db = db;
        this.inbox = inbox;
    }

    public void on(OrderPaid event) {
        db.inTransaction("shipping.schedule", () -> {
            if (!inbox.firstDelivery("shipping", event)) {
                return;
            }
            var shipments = db.table("shipments");
            shipments.put("S-" + (shipments.size() + 1), event.orderId());
        });
    }

    public int scheduledFor(String orderId) {
        return (int) db.table("shipments").values().stream().filter(orderId::equals).count();
    }
}
