package pl.training.workshop.m5.s08_constructor_call;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s08_constructor_call.step2.OrderCancelledEmail;
import pl.training.workshop.m5.s08_constructor_call.step2.OrderShippedEmail;

@DisplayName("m5/s08 step2")
final class Step2Test extends ConstructorCallContractTest {
    @Override
    protected CustomerMessage newShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        return new OrderShippedEmail(recipient, orderNumber, trackingNumber);
    }

    @Override
    protected CustomerMessage newCancelledEmail(String recipient, String orderNumber, String reason) {
        return new OrderCancelledEmail(recipient, orderNumber, reason);
    }
}
