package pl.training.exercises.m1.ex01_returns_findings.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m1.ex01_returns_findings.RefundCalculation;

/**
 * Dział zwrotów: ile oddać klientowi. Kod bez testów, przepisany kiedyś z {@code ShopManager.returnItem}.
 * Nie zmieniaj zachowania - w tym ćwiczeniu diagnozujesz, a nie naprawiasz.
 */
public class ReturnsDesk implements RefundCalculation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnsDesk() {
    }

    @Override
    public BigDecimal refund(BigDecimal paidPrice, BigDecimal catalogPrice, int qty, int daysSinceDelivery,
                             boolean damaged) {
        BigDecimal value = catalogPrice.multiply(BigDecimal.valueOf(qty));
        if (damaged) {
            return value;
        }
        if (daysSinceDelivery > 30) {
            return new BigDecimal("0.00");
        }
        if (daysSinceDelivery > 14) {
            BigDecimal half = value.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP).subtract(new BigDecimal("10.00"));
            return half.max(new BigDecimal("0.00"));
        }
        return value;
    }

    @Override
    public String customerNotice() {
        return "Do 14 dni zwracamy całą kwotę. Od 15. do 30. dnia zwracamy połowę wartości "
                + "pomniejszoną o 10.00 zł opłaty manipulacyjnej.";
    }
}
