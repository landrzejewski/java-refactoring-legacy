package pl.training.workshop.m9.s06_table_ownership.step3.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.step3.Schema;
import pl.training.workshop.m9.s06_table_ownership.step3.loyalty.LoyaltyService;

/**
 * Krok 1: moduł zamówień jest jedynym, który zapisuje tabelę {@code orders}. Punkty zleca programowi
 * lojalnościowemu, a płatność punktami oznacza przez własną operację {@link #markPaidWithPoints}.
 *
 * <p>Krok 2: tabelę {@code orders} także czyta już tylko ten moduł. Inni dostają {@link OrderSummary}.
 *
 * <p>Krok 3: moduł dostaje schemat z dostępem tylko do własnej tabeli.
 */
public class OrderService {
    private final Schema db;
    private final LoyaltyService loyalty;
    private int sequence;

    public OrderService(Schema db, LoyaltyService loyalty) {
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

    public OrderSummary summary(String orderId) {
        Map<String, Object> order = db.table("orders").get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return toSummary(order);
    }

    public List<OrderSummary> summaries() {
        return db.table("orders").values().stream().map(OrderService::toSummary).toList();
    }

    private static OrderSummary toSummary(Map<String, Object> order) {
        return new OrderSummary((String) order.get("id"), (String) order.get("customer_id"),
                (BigDecimal) order.get("total"), statusOf((String) order.get("status")));
    }

    // jedyne miejsce, które zna kody statusów w tabeli
    private static OrderStatus statusOf(String code) {
        return switch (code) {
            case "N" -> OrderStatus.NEW;
            case "P" -> OrderStatus.PAID;
            case "L" -> OrderStatus.PAID_WITH_POINTS;
            default -> throw new IllegalStateException("unknown status code " + code);
        };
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
