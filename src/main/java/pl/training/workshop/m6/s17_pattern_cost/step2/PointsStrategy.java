package pl.training.workshop.m6.s17_pattern_cost.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 2: interfejs z jedną implementacją usunięty. Klasa przejęła jego nazwę, więc deklaracje u klientów
 * ({@code PointsStrategy strategy}) się nie zmieniły. Reguła: 1 punkt za każde pełne 10 zł.
 *
 * <p>Gdy pojawi się drugi program punktowy, interfejs wyodrębnia się z powrotem (Extract Interface) -
 * wtedy będzie wiadomo, czym naprawdę różnią się warianty.
 */
class PointsStrategy {
    private static final BigDecimal POINT_VALUE = BigDecimal.TEN;

    int points(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        return amount.divide(POINT_VALUE, 0, RoundingMode.DOWN).intValueExact();
    }
}
