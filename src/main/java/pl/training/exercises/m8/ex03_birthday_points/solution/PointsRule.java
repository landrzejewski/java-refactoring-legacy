package pl.training.exercises.m8.ex03_birthday_points.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Reguła punktów: 1 punkt za każde pełne 10 zł; podwójnie dla stałego klienta albo w miesiącu urodzin.
 * Premie się nie sumują (decyzja właściciela programu). Mnożnik działa na liczbie punktów, nie na kwocie.
 */
final class PointsRule {
    private static final BigDecimal TEN = BigDecimal.TEN;

    private PointsRule() {
    }

    static int points(BigDecimal amount, boolean regular, LocalDate birthDate, LocalDate purchaseDate) {
        int points = amount.divide(TEN, 0, RoundingMode.DOWN).intValue();
        if (regular || isBirthdayMonth(birthDate, purchaseDate)) {
            points = points * 2;
        }
        return points;
    }

    private static boolean isBirthdayMonth(LocalDate birthDate, LocalDate purchaseDate) {
        return birthDate != null && birthDate.getMonth() == purchaseDate.getMonth();
    }
}
