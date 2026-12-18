package pl.training.workshop.m2.s03_test_points;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m2.s03_test_points.start.OrderConfirmationService;

/**
 * Test sprzężony z implementacją, w stylu spotykanym w kodzie legacy. Działa TYLKO dla start.
 *
 * <p>Po kroku 2 (jedno odczytanie stawki) pęka asercja liczby wywołań, po kroku 3 (Inline Method) pęka
 * refleksja na {@code calculateTotal}. Zachowanie obserwowalne jest w obu krokach takie samo, więc oba
 * niepowodzenia to fałszywe alarmy (slajd 2.3). Dowód: {@code Step2Test} i {@code Step3Test} uruchamiają
 * te same asercje i oczekują, że zawiodą.
 *
 * <p>Po {@code scripts/warsztat.sh jump m2/s03 2} ten test zrobi się czerwony - to zamierzony pokaz.
 */
@DisplayName("m2/s03 start - test sprzężony z implementacją (tylko start)")
final class ImplementationCoupledTest {
    @Test
    @DisplayName("prywatne calculateTotal przez refleksję daje 125.69")
    void privateMethodViaReflection() {
        var service = new OrderConfirmationService(TestPointsContractTest.VAT, (to, subject, body) -> { });
        ImplementationCoupledChecks.privateCalculateTotalReturns(service, TestPointsContractTest.SMALL.order(),
                new BigDecimal("125.69"));
    }

    @Test
    @DisplayName("stawka VAT odczytywana dwa razy na pozycję")
    void rateLookupsCounted() {
        ImplementationCoupledChecks.looksUpRateTwicePerTaxedItem(OrderConfirmationService::new);
    }
}
