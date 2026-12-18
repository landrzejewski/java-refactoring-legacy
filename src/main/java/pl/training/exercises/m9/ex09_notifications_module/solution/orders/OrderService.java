package pl.training.exercises.m9.ex09_notifications_module.solution.orders;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex09_notifications_module.solution.common.DomainEvents;
import pl.training.exercises.m9.ex09_notifications_module.solution.common.ShopDb;

/** Zamówienia publikują fakty i nie wiedzą, kto i jak o nich powiadamia. */
public class OrderService {
    private final DomainEvents events;
    private int seq = 0;

    public OrderService(DomainEvents events) {
        this.events = events;
    }

    public String placeOrder(String customerId, BigDecimal total, boolean express) {
        Object[] c = ShopDb.CUSTOMERS.get(customerId);
        if (c == null) {
            return "ERR unknown customer " + customerId;
        }
        seq++;
        String id = "ZAM-" + seq;
        ShopDb.ORDERS.put(id, new Object[]{id, customerId, total, "NEW", express});
        events.publish(new OrderPlaced(id, customerId, total));
        return id;
    }

    public String pay(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        if (o == null || !"NEW".equals(o[3])) {
            return "ERR cannot pay";
        }
        o[3] = "PAID";
        events.publish(new OrderPaid(orderId, (String) o[1], (BigDecimal) o[2]));
        return "OK";
    }

    public String ship(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        if (o == null || !"PAID".equals(o[3])) {
            return "ERR cannot ship";
        }
        o[3] = "SHIPPED";
        String carrier = (boolean) o[4] ? "KURIER-EXPRESS" : "KURIER";
        events.publish(new OrderShipped(orderId, (String) o[1], carrier));
        return "OK";
    }
}
