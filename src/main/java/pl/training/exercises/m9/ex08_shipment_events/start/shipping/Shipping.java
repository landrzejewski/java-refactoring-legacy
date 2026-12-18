package pl.training.exercises.m9.ex08_shipment_events.start.shipping;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.start.notifications.Notifications;
import pl.training.exercises.m9.ex08_shipment_events.start.orders.OrderTracking;

/**
 * Moduł wysyłki: właściciel tabeli {@code shipments}. Po nadaniu paczki sam woła powiadomienia i moduł zamówień.
 * Awaria któregokolwiek z nich wraca do magazynu jako błąd nadania - choć paczka już wyjechała.
 */
public class Shipping {
    private final Database db;
    private final Notifications notifications;
    private OrderTracking tracking;

    public Shipping(Database db, Notifications notifications) {
        this.db = db;
        this.notifications = notifications;
    }

    /** Wstrzykiwane po utworzeniu, bo moduł zamówień potrzebuje z kolei wysyłki - cykl. */
    public void setTracking(OrderTracking tracking) {
        this.tracking = tracking;
    }

    public void create(String shipmentId, String orderId, String customerId) {
        db.inTransaction("shipping.create", () -> db.table("shipments")
                .put(shipmentId, new ShipmentRow(shipmentId, orderId, customerId, "CREATED", null)));
    }

    public void dispatch(String shipmentId, String trackingNumber) {
        ShipmentRow row = find(shipmentId);
        db.inTransaction("shipping.dispatch", () -> db.table("shipments").put(shipmentId,
                new ShipmentRow(shipmentId, row.orderId(), row.customerId(), "DISPATCHED", trackingNumber)));
        notifications.parcelOnTheWay(row.customerId(), row.orderId(), trackingNumber);
        tracking.markInTransit(shipmentId);
    }

    public ShipmentRow find(String shipmentId) {
        return (ShipmentRow) db.table("shipments").get(shipmentId);
    }
}
