package pl.training.exercises.m8.ex03_birthday_points.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Reguła punktów: 1 punkt za każde pełne 10 zł, stały klient podwójnie. */
final class PointsRule {
    private static final BigDecimal TEN = BigDecimal.TEN;

    private PointsRule() {
    }

    static int points(BigDecimal amount, boolean regular) {
        int points = amount.divide(TEN, 0, RoundingMode.DOWN).intValue();
        if (regular) {
            points = points * 2;
        }
        return points;
    }
}
