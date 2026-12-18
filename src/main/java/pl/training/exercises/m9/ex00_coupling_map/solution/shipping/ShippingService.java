package pl.training.exercises.m9.ex00_coupling_map.solution.shipping;

import java.util.Map;

import pl.training.exercises.m9.ex00_coupling_map.Database;
import pl.training.exercises.m9.ex00_coupling_map.solution.notifications.NotificationService;

/** Wysyłka: nadaje paczkę, zapisuje przesyłkę i powiadamia klienta. */
public class ShippingService {
    private final Database db;
    private final NotificationService notifications;
    private int sequence;

    public ShippingService(Database db, NotificationService notifications) {
        this.db = db;
        this.notifications = notifications;
    }

    public String ship(String orderId) {
        Map<String, Object> order = db.select("orders", orderId);
        if (order == null || !"P".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " is not paid");
        }
        sequence++;
        String tracking = "TRK-" + sequence;
        db.insert("shipments", tracking, Map.of("tracking", tracking, "order_id", orderId,
                "address", order.get("address"), "carrier", "KURIER"));
        notifications.shipmentSent(orderId);
        db.update("orders", orderId, "status", "S");
        return tracking;
    }
}
