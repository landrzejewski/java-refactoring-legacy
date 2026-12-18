package pl.training.exercises.m6.ex14_shipping_zones_singleton;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m6.ex14_shipping_zones_singleton.start.LoadCounter;
import pl.training.exercises.m6.ex14_shipping_zones_singleton.start.ShippingCostCalculator;

@DisplayName("m6/ex14 start")
final class StartTest extends ShippingQuoteContractTest {
    @Override
    protected ShippingQuote newCalculator() {
        return new ShippingCostCalculator();
    }

    /** Pomiar PRZED zmianą: koszt, który uzasadnia Limit Instantiation (slajd 6.14). */
    @Test
    @DisplayName("pomiar: każdy kalkulator wczytuje tabelę stref od nowa")
    void everyCalculatorLoadsTheTable() {
        int before = LoadCounter.loads();
        for (int i = 0; i < 3; i++) {
            new ShippingCostCalculator().cost("00-950");
        }
        assertEquals(3, LoadCounter.loads() - before);
    }
}
