package pl.training.workshop.m9.s01_boundaries.step1.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s01_boundaries.step1.loyalty.PointsLedger;

/**
 * Krok 1: reguła punktów wyodrębniona do metody {@link #pointsFor(BigDecimal)} (Extract Method).
 * Nadal leży w module zamówień, ale ma już nazwę i jedno wejście - można ją przenieść jednym ruchem.
 */
public class OrderService {
    private final Map<String, Order> orders = new HashMap<>();
    private final PointsLedger ledger;
    private int sequence;

    public OrderService(PointsLedger ledger) {
        this.ledger = ledger;
    }

    public String placeOrder(String customerId, BigDecimal total) {
        sequence++;
        String id = "O-" + sequence;
        orders.put(id, new Order(id, customerId, total));
        return id;
    }

    public void markPaid(String orderId) {
        Order order = find(orderId);
        order.markPaid();
        ledger.add(order.customerId(), pointsFor(order.total()));
    }

    /** Program lojalnościowy: 1 punkt za każde pełne 10 zł. */
    private static int pointsFor(BigDecimal orderTotal) {
        return orderTotal.intValue() / 10;
    }

    public Order find(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return order;
    }
}
