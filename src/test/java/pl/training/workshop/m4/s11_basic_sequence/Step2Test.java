package pl.training.workshop.m4.s11_basic_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s11 step2")
final class Step2Test extends CheckoutCharacterizationTest {
    @Override
    protected ShopCheckout newCheckout(PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m4.s11_basic_sequence.step2.CheckoutService(gateway, mailer);
    }
}
