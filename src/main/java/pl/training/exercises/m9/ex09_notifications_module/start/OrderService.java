package pl.training.exercises.m9.ex09_notifications_module.start;

import java.math.BigDecimal;

/**
 * Zamówienia. Potwierdzenie złożenia wysyła samo (reguła powiadomień wewnątrz zamówień), a o płatności
 * i wysyłce informuje {@link NotificationService}, który... czyta z powrotem tabelę zamówień.
 */
public class OrderService {
    private final NotificationService notifications;
    private int seq = 0;

    public OrderService(NotificationService notifications) {
        this.notifications = notifications;
    }

    public String placeOrder(String customerId, BigDecimal total, boolean express) {
        Object[] c = ShopDb.CUSTOMERS.get(customerId);
        if (c == null) {
            return "ERR unknown customer " + customerId;
        }
        seq++;
        String id = "ZAM-" + seq;
        ShopDb.ORDERS.put(id, new Object[]{id, customerId, total, "NEW", express});
        String subject = "Zamowienie " + id + " przyjete, do zaplaty " + total + " zl";
        Mailer.email((String) c[2], subject);
        ShopDb.NOTIFICATIONS.add(new Object[]{customerId, "EMAIL", c[2], subject});
        return id;
    }

    public String pay(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        if (o == null || !"NEW".equals(o[3])) {
            return "ERR cannot pay";
        }
        o[3] = "PAID";
        notifications.paymentReceived(orderId);
        return "OK";
    }

    public String ship(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        if (o == null || !"PAID".equals(o[3])) {
            return "ERR cannot ship";
        }
        o[3] = "SHIPPED";
        notifications.shipped(orderId);
        return "OK";
    }
}
