package pl.training.exercises.m5.ex00a_archived_order.solution;

import java.math.BigDecimal;
import java.util.List;

/** Wspólny kod zamówienia i zamówienia archiwalnego: suma kwot pozycji. Współpracownik, nie klasa bazowa. */
final class OrderLines {
    private OrderLines() {
    }

    static BigDecimal total(List<BigDecimal> amounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal amount : amounts) {
            total = total.add(amount);
        }
        return total;
    }
}
