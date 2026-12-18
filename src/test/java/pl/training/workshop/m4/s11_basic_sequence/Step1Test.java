package pl.training.workshop.m4.s11_basic_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s11 step1")
final class Step1Test extends CheckoutCharacterizationTest {
    @Override
    protected ShopCheckout newCheckout(PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m4.s11_basic_sequence.step1.CheckoutService(gateway, mailer);
    }
}
