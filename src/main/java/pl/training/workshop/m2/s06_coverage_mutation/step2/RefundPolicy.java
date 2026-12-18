package pl.training.workshop.m2.s06_coverage_mutation.step2;

import java.math.BigDecimal;
import java.util.Objects;

import pl.training.workshop.m2.s06_coverage_mutation.RefundRules;

/**
 * Krok 2: Decompose Conditional i Extract Method - warunki i obliczenie dostają nazwy z regulaminu.
 *
 * <p>Każdy operator porównania stoi w jednym, nazwanym miejscu, a jego obie strony sprawdza kontrakt
 * (14/15 i 30/31 dni). Wynik dla kwoty równej opłacie to nadal {@code 0.00} (z {@code max}), a dla
 * kwoty mniejszej {@code 0} - „uproszczenie” do {@code signum() <= 0 ? ZERO} zmieniłoby skalę.
 */
public class RefundPolicy implements RefundRules {
    static final BigDecimal HALF = new BigDecimal("0.5"), FEE = new BigDecimal("10.00");
    static final int FULL_REFUND_DAYS = 14;
    static final int RETURN_WINDOW_DAYS = 30;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundPolicy() {
    }

    @Override
    public BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
        Objects.requireNonNull(paid);
        if (isAfterReturnWindow(daysSincePurchase)) {
            return BigDecimal.ZERO;
        }
        BigDecimal base = isLateReturn(daysSincePurchase) ? paid.multiply(HALF) : paid;
        return minusFee(base);
    }

    private static boolean isAfterReturnWindow(int days) {
        return days > RETURN_WINDOW_DAYS;
    }

    private static boolean isLateReturn(int days) {
        return days > FULL_REFUND_DAYS;
    }

    private static BigDecimal minusFee(BigDecimal amount) {
        return amount.subtract(FEE).max(BigDecimal.ZERO);
    }
}
