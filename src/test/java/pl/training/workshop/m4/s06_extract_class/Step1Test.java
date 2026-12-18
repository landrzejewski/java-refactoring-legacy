package pl.training.workshop.m4.s06_extract_class;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s06_extract_class.step1.Order;
import pl.training.workshop.m4.s06_extract_class.step1.OrderNotifier;

@DisplayName("m4/s06 step1")
final class Step1Test extends OrderContactContractTest {
    @Override
    protected OrderContact newOrder(String id, BigDecimal total, String name, String email, String phone,
            boolean marketingConsent) {
        return new Order(id, total, name, email, phone, marketingConsent);
    }

    @Override
    protected void notifyShipped(OrderContact order, Messaging messaging) {
        new OrderNotifier(messaging).orderShipped((Order) order);
    }
}
