package pl.training.exercises.m9.ex00_coupling_map.solution.orders;

import java.util.Map;

import pl.training.exercises.m9.ex00_coupling_map.Database;

/** Zamówienia: tabela {@code orders}, status jednoliterowym kodem ({@code N} nowe, {@code P} opłacone). */
public class OrderService {
    private final Database db;
    private int sequence;

    public OrderService(Database db) {
        this.db = db;
    }

    public String placeOrder(String customerId, String address) {
        sequence++;
        String id = "O-" + sequence;
        db.insert("orders", id, Map.of("id", id, "customer_id", customerId, "address", address, "status", "N"));
        return id;
    }

    public void markPaid(String orderId) {
        Map<String, Object> order = db.select("orders", orderId);
        if (order == null || !"N".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " cannot be paid");
        }
        db.update("orders", orderId, "status", "P");
    }
}
