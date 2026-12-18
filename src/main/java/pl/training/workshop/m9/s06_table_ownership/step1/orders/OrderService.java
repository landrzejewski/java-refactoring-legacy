package pl.training.workshop.m9.s06_table_ownership.step1.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.step1.Database;
import pl.training.workshop.m9.s06_table_ownership.step1.loyalty.LoyaltyService;

/**
 * Krok 1: moduł zamówień jest jedynym, który zapisuje tabelę {@code orders}. Punkty zleca programowi
 * lojalnościowemu, a płatność punktami oznacza przez własną operację {@link #markPaidWithPoints}.
 */
public class OrderService {
    private final Database db;
    private final LoyaltyService loyalty;
    private int sequence;

    public OrderService(Database db, LoyaltyService loyalty) {
        this.db = db;
        this.loyalty = loyalty;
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
        Map<String, Object> order = newOrder(orderId);
        order.put("status", "P");
        loyalty.awardFor((String) order.get("customer_id"), (BigDecimal) order.get("total"));
    }

    /** Operacja dla programu lojalnościowego: zamówienie opłacone punktami. */
    public void markPaidWithPoints(String orderId) {
        newOrder(orderId).put("status", "L");
    }

    private Map<String, Object> newOrder(String orderId) {
        Map<String, Object> order = db.table("orders").get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        if (!"N".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " is not new");
        }
        return order;
    }
}
