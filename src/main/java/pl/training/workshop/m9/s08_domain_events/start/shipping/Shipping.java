package pl.training.workshop.m9.s08_domain_events.start.shipping;

import pl.training.workshop.m9.s08_domain_events.Database;

/** Moduł wysyłki: właściciel tabeli {@code shipments}. */
public class Shipping {
    private final Database db;

    public Shipping(Database db) {
        this.db = db;
    }

    public void schedule(String orderId) {
        db.inTransaction("shipping.schedule", () -> {
            var shipments = db.table("shipments");
            shipments.put("S-" + (shipments.size() + 1), orderId);
        });
    }

    public int scheduledFor(String orderId) {
        return (int) db.table("shipments").values().stream().filter(orderId::equals).count();
    }
}
