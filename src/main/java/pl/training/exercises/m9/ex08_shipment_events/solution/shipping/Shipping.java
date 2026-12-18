package pl.training.exercises.m9.ex08_shipment_events.solution.shipping;

import java.time.Clock;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.Outbox;

/** Moduł wysyłki: zmienia swoją tabelę i zapisuje zdarzenie w tej samej transakcji. Nie zna odbiorców. */
public class Shipping {
    private final Database db;
    private final Outbox outbox;
    private final Clock clock;

    public Shipping(Database db, Outbox outbox, Clock clock) {
        this.db = db;
        this.outbox = outbox;
        this.clock = clock;
    }

    public void create(String shipmentId, String orderId, String customerId) {
        db.inTransaction("shipping.create", () -> db.table("shipments")
                .put(shipmentId, new ShipmentRow(shipmentId, orderId, customerId, "CREATED", null)));
    }

    public void dispatch(String shipmentId, String trackingNumber) {
        ShipmentRow row = find(shipmentId);
        db.inTransaction("shipping.dispatch", () -> {
            db.table("shipments").put(shipmentId,
                    new ShipmentRow(shipmentId, row.orderId(), row.customerId(), "DISPATCHED", trackingNumber));
            outbox.add(new ShipmentDispatched(shipmentId, row.orderId(), row.customerId(), trackingNumber,
                    clock.instant()));
        });
    }

    public String statusOf(String shipmentId) {
        return find(shipmentId).status();
    }

    private ShipmentRow find(String shipmentId) {
        return (ShipmentRow) db.table("shipments").get(shipmentId);
    }
}
