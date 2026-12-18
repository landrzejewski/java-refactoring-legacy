package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

@DisplayName("m2/s05 step1")
final class Step1Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout(TaxRates rates, OrderRepository orders, MailSender mails,
            PaymentGateway payments) {
        return new pl.training.workshop.m2.s05_test_doubles.step1.CheckoutService(rates, orders, mails, payments);
    }

    /** Kontrakt w rolach przechodzi, przemockowany test pęka: fałszywy alarm, nie regresja. */
    @Test
    @DisplayName("fałszywy alarm: przemockowany test pęka, choć zachowanie się nie zmieniło")
    void overmockedTestRaisesFalseAlarm() {
        assertThrows(AssertionFailedError.class, () -> OvermockedCheckoutScenario.run(
                pl.training.workshop.m2.s05_test_doubles.step1.CheckoutService::new));
    }
}
