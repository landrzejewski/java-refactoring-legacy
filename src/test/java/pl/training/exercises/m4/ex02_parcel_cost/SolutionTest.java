package pl.training.exercises.m4.ex02_parcel_cost;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m4/ex02 solution")
final class SolutionTest extends ParcelPricingContractTest {
    @Override
    protected ParcelPricing newCalculator(java.time.Clock clock) {
        return new pl.training.exercises.m4.ex02_parcel_cost.solution.ParcelCostCalculator(clock);
    }

    /** Świadoma zmiana zachowania w rozwiązaniu: jedna chwila na wycenę. To już nie refaktoryzacja. */
    @Override
    protected boolean readsClockOnce() {
        return true;
    }

    @Test
    @DisplayName("rozwiązanie czyta zegar dokładnie raz na wycenę")
    void clockIsReadOnce() {
        TickingClock clock = new TickingClock(ZoneOffset.UTC, List.of(Instant.parse("2026-03-10T09:30:00Z")));
        newCalculator(clock).quote(new Parcel(new BigDecimal("1.00"), 10, 10, 10, null));
        assertEquals(1, clock.reads());
    }
}
