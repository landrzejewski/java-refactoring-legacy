package pl.training.workshop.exercise.m3.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Kaucje i opłaty za spóźniony zwrot. */
public final class ChargeCalculator {
    public BigDecimal charge(String equipment, int units, boolean deposit, boolean late, boolean insured) {
        BigDecimal unit = switch (equipment) {
            case "EBIKE" -> deposit ? new BigDecimal("500.00") : new BigDecimal("120.00");
            case "KAYAK" -> deposit ? new BigDecimal("300.00") : new BigDecimal("80.00");
            default -> deposit ? new BigDecimal("200.00") : new BigDecimal("60.00");
        };
        if (deposit && insured) {
            unit = unit.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
        if (late && !deposit) {
            unit = unit.multiply(new BigDecimal("1.5"));
        }
        return unit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
    }
}
