package pl.training.workshop.m9.s01_boundaries.start.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s01_boundaries.start.loyalty.PointsLedger;

/**
 * Start: moduł zamówień zna regułę programu lojalnościowego i sam zapisuje punkty w jego księdze.
 * Zmianę reguły punktów zgłasza dział lojalności, a trzeba ją wprowadzić w module zamówień.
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
        // program lojalnościowy: 1 punkt za każde pełne 10 zł
        int points = order.total().intValue() / 10;
        ledger.add(order.customerId(), points);
    }

    public Order find(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return order;
    }
}
