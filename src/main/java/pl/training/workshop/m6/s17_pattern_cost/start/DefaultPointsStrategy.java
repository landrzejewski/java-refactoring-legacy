package pl.training.workshop.m6.s17_pattern_cost.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Jedyna implementacja strategii: 1 punkt za każde pełne 10 zł. */
class DefaultPointsStrategy implements PointsStrategy {
    private static final BigDecimal POINT_VALUE = BigDecimal.TEN;

    @Override
    public int points(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        return amount.divide(POINT_VALUE, 0, RoundingMode.DOWN).intValueExact();
    }
}
