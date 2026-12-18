package pl.training.exercises.m9.ex09_notifications_module.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m9.ex09_notifications_module.ShopOperations;

/**
 * Start: sklep w jednym pakiecie, wszystko publiczne, wspólna baza {@link ShopDb}. Powiadomienia są splecione
 * z zamówieniami w obie strony.
 *
 * <p>Punkt wejścia testów: {@code new ShopApp()} i {@link #resetAll()} - nie zmieniaj ich.
 */
public class ShopApp implements ShopOperations {
    private final CustomerService customers = new CustomerService();
    private final NotificationService notifications = new NotificationService();
    private final OrderService orders = new OrderService(notifications);

    /** Czyści stan statyczny (tabele i bramkę). Używane przez testy. */
    public static void resetAll() {
        ShopDb.reset();
        Mailer.reset();
    }

    @Override
    public void registerCustomer(String id, String name, String email, String phone) {
        customers.registerCustomer(id, name, email, phone);
    }

    @Override
    public void changePhone(String customerId, String phone) {
        customers.changePhone(customerId, phone);
    }

    @Override
    public String placeOrder(String customerId, BigDecimal total, boolean express) {
        return orders.placeOrder(customerId, total, express);
    }

    @Override
    public String pay(String orderId) {
        return orders.pay(orderId);
    }

    @Override
    public String ship(String orderId) {
        return orders.ship(orderId);
    }

    @Override
    public List<String> notificationHistory(String customerId) {
        return notifications.history(customerId);
    }

    @Override
    public List<String> outbox() {
        return List.copyOf(Mailer.SENT);
    }
}
