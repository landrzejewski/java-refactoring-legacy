package pl.training.workshop.m9.s06_table_ownership.start.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.start.Database;

/** Moduł zamówień. Zapisuje też tabelę punktów - reguła naliczania należy do lojalności, a jest tutaj. */
public class OrderService {
    private final Database db;
    private int sequence;

    public OrderService(Database db) {
        this.db = db;
    }

    public String placeOrder(String customerId, BigDecimal total) {
        String id = "O-" + (++sequence);
        Map<String, Object> row = new HashMap<>();
        row.put("id", id);
        row.put("customer_id", customerId);
        row.put("total", total);
        row.put("status", "N");
        db.table("orders").put(id, row);
        return id;
    }

    public void payByCard(String orderId) {
        Map<String, Object> order = db.table("orders").get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        if (!"N".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " is not new");
        }
        order.put("status", "P");
        // punkty: 1 za każde pełne 10 zł - zapis prosto do tabeli programu lojalnościowego
        String customerId = (String) order.get("customer_id");
        int points = ((BigDecimal) order.get("total")).intValue() / 10;
        Map<String, Object> account = db.table("loyalty_points").computeIfAbsent(customerId, id -> {
            Map<String, Object> row = new HashMap<>();
            row.put("customer_id", id);
            row.put("balance", 0);
            return row;
        });
        account.put("balance", (int) account.get("balance") + points);
    }
}
