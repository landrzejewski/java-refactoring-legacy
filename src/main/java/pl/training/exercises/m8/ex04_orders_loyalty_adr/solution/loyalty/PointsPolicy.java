package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Wnętrze modułu lojalności: reguła naliczania (1 punkt za pełne 10 zł). */
public class PointsPolicy {
    public int pointsFor(BigDecimal total) {
        return total.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
    }
}
