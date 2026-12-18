package pl.training.exercises.m9.ex08_shipment_events.solution.orders;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.Inbox;
import pl.training.exercises.m9.ex08_shipment_events.solution.shipping.ShipmentDispatched;

/**
 * Projekcja statusu zamówienia (tabela odczytowa {@code order_tracking}) aktualizowana zdarzeniami.
 * Dopisanie numeru nie jest idempotentne samo z siebie, więc pilnuje go skrzynka odbiorcza.
 */
public class OrderTracking {
    private final Database db;
    private final Inbox inbox;

    public OrderTracking(Database db, Inbox inbox) {
        this.db = db;
        this.inbox = inbox;
    }

    public void on(ShipmentDispatched event) {
        db.inTransaction("orders.tracking", () -> {
            if (!inbox.firstDelivery("order-tracking", event)) {
                return;
            }
            List<String> numbers = new ArrayList<>(trackingNumbers(event.orderId()));
            numbers.add(event.trackingNumber());
            db.table("order_tracking").put(event.orderId(), List.copyOf(numbers));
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
