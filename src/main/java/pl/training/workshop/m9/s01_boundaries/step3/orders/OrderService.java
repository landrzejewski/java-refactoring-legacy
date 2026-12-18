package pl.training.workshop.m9.s01_boundaries.step3.orders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s01_boundaries.step3.loyalty.LoyaltyProgram;

/**
 * Krok 3: moduł zamówień zna tylko wejście modułu lojalności. Nie wie, jak liczy się punkty ani gdzie się je
 * zapisuje. Zmiana reguły punktów nie dotyka już tego pliku.
 */
public class OrderService {
    private final Map<String, Order> orders = new HashMap<>();
    private final LoyaltyProgram loyalty;
    private int sequence;

    public OrderService(LoyaltyProgram loyalty) {
        this.loyalty = loyalty;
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
        loyalty.awardFor(order.customerId(), order.total());
    }

    public Order find(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        return order;
    }
}
