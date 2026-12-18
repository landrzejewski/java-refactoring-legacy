package pl.training.workshop.m9.s06_table_ownership.step3.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.step3.Schema;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderService;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderStatus;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderSummary;

/**
 * Krok 1: program lojalnościowy jest jedynym, który zapisuje tabelę {@code loyalty_points}, i sam stosuje
 * regułę naliczania ({@link #awardFor}). Status zamówienia zmienia przez operację modułu zamówień.
 * Krok 2: dane zamówienia dostaje od modułu zamówień jako {@link OrderSummary}.
 * Krok 3: moduł dostaje schemat z dostępem tylko do {@code loyalty_points}.
 */
public class LoyaltyService {
    private final Schema db;
    private OrderService orders;

    public LoyaltyService(Schema db) {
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
        OrderSummary order = orders.summary(orderId);
        // status sprawdzamy przed punktami: kolejność warunków decyduje o zgłaszanym błędzie
        if (order.status() != OrderStatus.NEW) {
            throw new IllegalStateException("order " + orderId + " is not new");
        }
        String customerId = order.customerId();
        int cost = order.total().multiply(BigDecimal.TEN).setScale(0, RoundingMode.UP).intValueExact();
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
