package pl.training.exercises.m3.ex05_carrier_strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m3/ex05 solution")
final class SolutionTest extends CarrierDeskContractTest {
    @Override
    protected CarrierDesk shipping() {
        return new pl.training.exercises.m3.ex05_carrier_strategy.solution.Shipping();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex05_carrier_strategy.solution";
    }

    /** DHL to nowa funkcja: osobny commit i osobne testy. */
    @Override
    protected List<String> carriers() {
        return List.of("DPD", "INPOST", "DHL");
    }

    @Test
    @DisplayName("DHL: 18.49, limit 31.5 kg, link śledzenia")
    void dhl() {
        assertEquals(new BigDecimal("18.49"), shipping().quote("DHL", new BigDecimal("31.5")));
        assertEquals("https://www.dhl.com/pl-pl/home/sledzenie.html?tracking-id=W3", shipping().trackingUrl("DHL", "W3"));
    }
}
