package pl.training.workshop.m4.s11_basic_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s11 step3")
final class Step3Test extends CheckoutCharacterizationTest {
    @Override
    protected ShopCheckout newCheckout(PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m4.s11_basic_sequence.step3.CheckoutService(gateway, mailer);
    }
}
