package pl.training.workshop.m5.s08_constructor_call;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s08_constructor_call.step3.OrderCancelledEmail;
import pl.training.workshop.m5.s08_constructor_call.step3.OrderShippedEmail;

@DisplayName("m5/s08 step3")
final class Step3Test extends ConstructorCallContractTest {
    @Override
    protected CustomerMessage newShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        return new OrderShippedEmail(recipient, orderNumber, trackingNumber);
    }

    @Override
    protected CustomerMessage newCancelledEmail(String recipient, String orderNumber, String reason) {
        return new OrderCancelledEmail(recipient, orderNumber, reason);
    }
}
