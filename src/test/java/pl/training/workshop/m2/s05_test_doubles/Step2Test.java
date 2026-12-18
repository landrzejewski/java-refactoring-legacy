package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

@DisplayName("m2/s05 step2")
final class Step2Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout(TaxRates rates, OrderRepository orders, MailSender mails,
            PaymentGateway payments) {
        return new pl.training.workshop.m2.s05_test_doubles.step2.CheckoutService(rates, orders, mails, payments);
    }

    /**
     * Kontrakt w rolach przechodzi, przemockowany test pęka: fałszywy alarm, nie regresja. Żeby było widać
     * przyczynę z kroku 2, a nie z kroku 1, przemockowany test jest tu już „poprawiony” po kroku 1 (dwa odczyty
     * stawki) - i mimo to pęka, bo oczekiwał ponownego odczytu {@code find}.
     */
    @Test
    @DisplayName("fałszywy alarm: przemockowany test pęka drugi raz, bo oczekiwał wywołania find")
    void overmockedTestRaisesFalseAlarm() {
        var error = assertThrows(AssertionFailedError.class, () -> OvermockedCheckoutScenario.run(
                pl.training.workshop.m2.s05_test_doubles.step2.CheckoutService::new,
                "rateFor PL", "rateFor PL", "charge 4111 123.00", "nextId", "save", "find ZAM-1",
                "send jan@example.com"));
        assertTrue(error.getMessage().contains("find ZAM-1"), error.getMessage());
    }
}
