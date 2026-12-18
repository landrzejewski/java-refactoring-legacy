package pl.training.workshop.m2.s03_test_points;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m2/s03 step2")
final class Step2Test extends TestPointsContractTest {
    @Override
    protected OrderConfirmations newService(VatRates rates, Mailer mailer) {
        return new pl.training.workshop.m2.s03_test_points.step2.OrderConfirmationService(rates, mailer);
    }

    /** Krok 2 zmienił liczbę odczytów stawki, nie zachowanie: test sprzężony zgłasza fałszywy alarm. */
    @Test
    @DisplayName("fałszywy alarm: test liczący wywołania VatRates pęka, choć kwoty się nie zmieniły")
    void countingTestRaisesFalseAlarm() {
        assertThrows(AssertionError.class, () -> ImplementationCoupledChecks.looksUpRateTwicePerTaxedItem(
                pl.training.workshop.m2.s03_test_points.step2.OrderConfirmationService::new));
    }
}
