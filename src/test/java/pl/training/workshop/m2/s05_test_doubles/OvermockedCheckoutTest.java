package pl.training.workshop.m2.s05_test_doubles;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m2.s05_test_doubles.start.CheckoutService;

/**
 * Przemockowany test - działa TYLKO dla start. {@code Step1Test} i {@code Step2Test} pokazują, że na kolejnych
 * krokach pęka, choć kontrakt w rolach przechodzi. Po {@code scripts/warsztat.sh jump m2/s05 1} ten test
 * zrobi się czerwony - to zamierzony pokaz fałszywego alarmu.
 */
@DisplayName("m2/s05 start - przemockowany test (tylko start)")
final class OvermockedCheckoutTest {
    @Test
    @DisplayName("każde wywołanie każdego współpracownika w ustalonej kolejności")
    void everyCallInFixedOrder() {
        OvermockedCheckoutScenario.run(CheckoutService::new);
    }
}
