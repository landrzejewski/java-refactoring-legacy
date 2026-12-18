package pl.training.exercises.m9.ex00_coupling_map.solution.notifications;

import java.util.Map;

import pl.training.exercises.m9.ex00_coupling_map.Database;

/** Powiadomienia: SMS, gdy klient podał telefon, w przeciwnym razie e-mail. Wysłane trafiają do tabeli {@code notifications}. */
public class NotificationService {
    private final Database db;
    private int sequence;

    public NotificationService(Database db) {
        this.db = db;
    }

    public void shipmentSent(String orderId) {
        Map<String, Object> order = db.select("orders", orderId);
        String customerId = (String) order.get("customer_id");
        Map<String, Object> customer = db.select("customers", customerId);
        String tracking = null;
        for (Map<String, Object> shipment : db.selectAll("shipments")) {
            if (orderId.equals(shipment.get("order_id"))) {
                tracking = (String) shipment.get("tracking");
            }
        }
        String phone = (String) customer.get("phone");
        String email = (String) customer.get("email");
        String recipient;
        if (!phone.isBlank()) {
            recipient = "sms:" + phone;
        } else if (!email.isBlank()) {
            recipient = email;
        } else {
            throw new IllegalStateException("customer " + customerId + " has no contact");
        }
        sequence++;
        db.insert("notifications", "N-" + sequence, Map.of("recipient", recipient,
                "text", "Paczka " + orderId + " w drodze, numer " + tracking));
    }
}
