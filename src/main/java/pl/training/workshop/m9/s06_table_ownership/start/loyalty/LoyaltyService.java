package pl.training.workshop.m9.s06_table_ownership.start.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.start.Database;

/** Program lojalnościowy. Przy płatności punktami sam zmienia status w tabeli zamówień ({@code "L"}). */
public class LoyaltyService {
    private final Database db;

    public LoyaltyService(Database db) {
        this.db = db;
    }

    public int balanceOf(String customerId) {
        Map<String, Object> account = db.table("loyalty_points").get(customerId);
        return account == null ? 0 : (int) account.get("balance");
    }

    public void grant(String customerId, int points) {
        account(customerId).put("balance", balanceOf(customerId) + points);
    }

    public void payWithPoints(String orderId) {
        Map<String, Object> order = db.table("orders").get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        if (!"N".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " is not new");
        }
        String customerId = (String) order.get("customer_id");
        int cost = ((BigDecimal) order.get("total")).multiply(BigDecimal.TEN).setScale(0, RoundingMode.UP).intValueExact();
        int balance = balanceOf(customerId);
        if (balance < cost) {
            throw new IllegalStateException("not enough points: " + balance + " < " + cost);
        }
        account(customerId).put("balance", balance - cost);
        order.put("status", "L");
    }

    private Map<String, Object> account(String customerId) {
        return db.table("loyalty_points").computeIfAbsent(customerId, id -> {
            Map<String, Object> row = new HashMap<>();
            row.put("customer_id", id);
            row.put("balance", 0);
            return row;
        });
    }
}
