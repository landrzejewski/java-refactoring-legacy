package pl.training.exercises.m1.ex01_returns_findings;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Rozwiązanie wzorcowe. Grupa „granice” to testy, które uczestnik pisze sam - przechodzą też na start. */
@DisplayName("m1/ex01 solution")
final class SolutionTest extends ReturnsDeskContractTest {
    private static final BigDecimal PRICE = new BigDecimal("100.00");

    @Override
    protected RefundCalculation desk() {
        return new pl.training.exercises.m1.ex01_returns_findings.solution.ReturnsDesk();
    }

    @Override
    protected Map<Observation, Finding> findings() {
        return pl.training.exercises.m1.ex01_returns_findings.solution.ReturnsDeskFindings.all();
    }

    @Nested
    @DisplayName("granice (wzorzec testów do napisania przez uczestnika)")
    class Boundaries {
        @Test
        @DisplayName("14. dzień: jeszcze pełny zwrot (> 14, a nie >= 14)")
        void dayFourteenFull() {
            assertEquals("100.00", desk().refund(PRICE, PRICE, 1, 14, false).toPlainString());
        }

        @Test
        @DisplayName("15. dzień: już połowa minus opłata")
        void dayFifteenHalf() {
            assertEquals("40.00", desk().refund(PRICE, PRICE, 1, 15, false).toPlainString());
        }

        @Test
        @DisplayName("30. dzień: jeszcze połowa minus opłata")
        void dayThirtyHalf() {
            assertEquals("40.00", desk().refund(PRICE, PRICE, 1, 30, false).toPlainString());
        }

        @Test
        @DisplayName("31. dzień: zwrot 0.00")
        void dayThirtyOneNothing() {
            assertEquals("0.00", desk().refund(PRICE, PRICE, 1, 31, false).toPlainString());
        }
    }
}
