package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/**
 * Druga strona nadmiaru mocków: przemockowany test nie sprawdza wyniku, więc przepuszcza prawdziwą regresję
 * (zapis kwoty netto), którą test w rolach wykrywa od razu.
 */
@DisplayName("m2/s05 ślepa plamka przemockowanego testu")
final class OvermockedBlindSpotTest {
    @Test
    @DisplayName("przemockowany test jest ZIELONY dla serwisu, który zapisuje kwotę netto")
    void overmockedTestMissesWrongTotal() {
        OvermockedCheckoutScenario.run(NetInsteadOfGrossCheckout::new);
    }

    @Test
    @DisplayName("test w rolach (fake repozytorium, weryfikacja stanu) jest CZERWONY dla tej samej regresji")
    void roleBasedTestCatchesWrongTotal() {
        assertThrows(AssertionFailedError.class,
                () -> CheckoutContractTest.slideExample(NetInsteadOfGrossCheckout::new));
    }
}
