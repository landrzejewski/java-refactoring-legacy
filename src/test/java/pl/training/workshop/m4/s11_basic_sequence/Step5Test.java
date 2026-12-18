package pl.training.workshop.m4.s11_basic_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s11 step5")
final class Step5Test extends CheckoutCharacterizationTest {
    @Override
    protected ShopCheckout newCheckout(PaymentGateway gateway, Mailer mailer) {
        return new pl.training.workshop.m4.s11_basic_sequence.step5.CheckoutService(gateway, mailer);
    }
}
