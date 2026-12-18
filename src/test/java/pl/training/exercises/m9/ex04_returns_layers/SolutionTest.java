package pl.training.exercises.m9.ex04_returns_layers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.Reason;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRejected;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRequest;

@DisplayName("m9/ex04 solution")
final class SolutionTest extends ReturnsLayersContractTest {
    @Override
    protected ReturnsApi newApp() {
        return new pl.training.exercises.m9.ex04_returns_layers.solution.ReturnsApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex04_returns_layers.solution";
    }

    /** Łapie model anemiczny: gdyby kwota była liczona w przypadku użycia, dziedzina nie miałaby jej skąd znać. */
    @Test
    @DisplayName("dziedzina bez infrastruktury: kwota zwrotu po 14 dniach")
    void domainComputesRefundWithoutInfrastructure() {
        ReturnRequest request = ReturnRequest.request("ZW-9", "ZAM-7", new BigDecimal("129.99"), 15, Reason.CHANGED_MIND);

        assertEquals(new BigDecimal("55.00"), request.refund());
    }

    @Test
    @DisplayName("dziedzina bez infrastruktury: odrzucenie po terminie")
    void domainRejectsWithoutInfrastructure() {
        var error = assertThrows(ReturnRejected.class,
                () -> ReturnRequest.request("ZW-9", "ZAM-7", BigDecimal.TEN, 31, Reason.DAMAGED));

        assertEquals("return period expired", error.getMessage());
    }
}
