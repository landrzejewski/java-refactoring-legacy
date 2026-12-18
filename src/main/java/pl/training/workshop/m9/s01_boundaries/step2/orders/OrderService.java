package pl.training.workshop.m9.s01_boundaries.step2.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s01_boundaries.step2.loyalty.PointsLedger;
import pl.training.workshop.m9.s01_boundaries.step2.loyalty.PointsPolicy;

/**
 * Krok 2: reguła punktów jest w module lojalności ({@link PointsPolicy}). Zamówienia nadal jednak decydują,
 * kiedy ją zastosować, i same zapisują wynik w cudzej księdze - znają dwie klasy wnętrza lojalności.
 */
public class OrderService {
    private final Map<String, Order> orders = new HashMap<>();
    private final PointsLedger ledger;
    private final PointsPolicy pointsPolicy = new PointsPolicy();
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
        ledger.add(order.customerId(), pointsPolicy.pointsFor(order.total()));
    }

    public Order find(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return order;
    }
}
