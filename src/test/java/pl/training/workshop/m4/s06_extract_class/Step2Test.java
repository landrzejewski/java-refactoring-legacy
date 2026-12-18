package pl.training.workshop.m4.s06_extract_class;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s06_extract_class.step2.Order;
import pl.training.workshop.m4.s06_extract_class.step2.OrderNotifier;

@DisplayName("m4/s06 step2")
final class Step2Test extends OrderContactContractTest {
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
