package pl.training.workshop.m2.s03_test_points;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m2/s03 step3")
final class Step3Test extends TestPointsContractTest {
    @Override
    protected OrderConfirmations newService(VatRates rates, Mailer mailer) {
        return new pl.training.workshop.m2.s03_test_points.step3.OrderConfirmationService(rates, mailer);
    }

    /** Krok 3 usunął prywatny delegat: test przez refleksję pęka, choć zachowanie jest to samo. */
    @Test
    @DisplayName("fałszywy alarm: test wołający prywatne calculateTotal przez refleksję pęka")
    void reflectionTestRaisesFalseAlarm() {
        var service = newService(VAT, (to, subject, body) -> { });
        assertThrows(AssertionError.class, () -> ImplementationCoupledChecks.privateCalculateTotalReturns(
                service, SMALL.order(), new java.math.BigDecimal("125.69")));
    }
}
