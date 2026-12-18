package pl.training.exercises.m9.ex08_shipment_events.start.orders;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.start.shipping.ShipmentRow;
import pl.training.exercises.m9.ex08_shipment_events.start.shipping.Shipping;

/**
 * Projekcja statusu zamówienia (tabela odczytowa {@code order_tracking}: zamówienie -> numery przesyłek).
 * Dostaje tylko numer przesyłki, więc po zamówienie i numer przewoźnika wraca do modułu wysyłki.
 */
public class OrderTracking {
    private final Database db;
    private final Shipping shipping;

    public OrderTracking(Database db, Shipping shipping) {
        this.db = db;
        this.shipping = shipping;
    }

    public void markInTransit(String shipmentId) {
        ShipmentRow shipment = shipping.find(shipmentId);
        db.inTransaction("orders.tracking", () -> {
            List<String> numbers = new ArrayList<>(trackingNumbers(shipment.orderId()));
            numbers.add(shipment.trackingNumber());
            db.table("order_tracking").put(shipment.orderId(), List.copyOf(numbers));
        });
    }

    public String statusOf(String orderId) {
        List<String> numbers = trackingNumbers(orderId);
        return numbers.isEmpty() ? "OCZEKUJE" : "W DRODZE: " + String.join(", ", numbers);
    }

    @SuppressWarnings("unchecked")
    private List<String> trackingNumbers(String orderId) {
        return (List<String>) db.table("order_tracking").getOrDefault(orderId, List.of());
    }
}
