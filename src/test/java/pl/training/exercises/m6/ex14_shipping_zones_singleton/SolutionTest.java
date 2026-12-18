package pl.training.exercises.m6.ex14_shipping_zones_singleton;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m6.ex14_shipping_zones_singleton.solution.LoadCounter;
import pl.training.exercises.m6.ex14_shipping_zones_singleton.solution.ShippingCostCalculator;

@DisplayName("m6/ex14 solution")
final class SolutionTest extends ShippingQuoteContractTest {
    @Override
    protected ShippingQuote newCalculator() {
        return new ShippingCostCalculator();
    }

    @Override
    protected ShippingQuote calculatorWith(ShippingZones zones) {
        return new ShippingCostCalculator(zones);
    }

    /** Pomiar PO zmianie. Pierwsze wywołanie może wczytać tabelę (enum inicjalizuje się leniwie), kolejne już nie. */
    @Test
    @DisplayName("pomiar: kolejne kalkulatory nie wczytują tabeli ponownie")
    void tableIsLoadedOnce() {
        new ShippingCostCalculator().cost("00-950");
        int before = LoadCounter.loads();
        for (int i = 0; i < 3; i++) {
            new ShippingCostCalculator().cost("00-950");
        }
        assertEquals(0, LoadCounter.loads() - before);
        assertEquals(1, LoadCounter.loads(), "jedno wczytanie na ClassLoader");
    }
}
