package pl.training.workshop.m2.s01_observable_behavior;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s01 step3")
final class Step3Test extends ObservableBehaviorContractTest {
    @Override
    protected Payments newPaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m2.s01_observable_behavior.step3.PaymentService(book, gateway, mailer);
    }
}
