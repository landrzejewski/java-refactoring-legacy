package pl.training.workshop.m9.s06_table_ownership.step1.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.step1.Database;
import pl.training.workshop.m9.s06_table_ownership.step1.orders.OrderService;

/**
 * Krok 1: program lojalnościowy jest jedynym, który zapisuje tabelę {@code loyalty_points}, i sam stosuje
 * regułę naliczania ({@link #awardFor}). Status zamówienia zmienia przez operację modułu zamówień.
 * Tabelę {@code orders} jeszcze czyta - odczyty porządkuje krok 2.
 */
public class LoyaltyService {
    private final Database db;
    private OrderService orders;

    public LoyaltyService(Database db) {
        this.db = db;
    }

    /** Zależność zwrotna: orders woła loyalty, a loyalty woła orders. Ten cykl usuwają zdarzenia (scena m9/s08). */
    public void useOrders(OrderService orders) {
        this.orders = orders;
    }

    public int balanceOf(String customerId) {
        Map<String, Object> account = db.table("loyalty_points").get(customerId);
        return account == null ? 0 : (int) account.get("balance");
    }

    public void grant(String customerId, int points) {
        account(customerId).put("balance", balanceOf(customerId) + points);
    }

    /** Reguła programu: 1 punkt za każde pełne 10 zł. Zwraca liczbę przyznanych punktów. */
    public int awardFor(String customerId, BigDecimal orderTotal) {
        int points = orderTotal.intValue() / 10;
        grant(customerId, points);
        return points;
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
        orders.markPaidWithPoints(orderId);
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
