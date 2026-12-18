package pl.training.workshop.m2.s01_observable_behavior;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s01 step2")
final class Step2Test extends ObservableBehaviorContractTest {
    @Override
    protected Payments newPaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m2.s01_observable_behavior.step2.PaymentService(book, gateway, mailer);
    }
}
