package pl.training.workshop.m2.s06_coverage_mutation.step1;

import java.math.BigDecimal;
import java.util.Objects;

import pl.training.workshop.m2.s06_coverage_mutation.RefundRules;

/**
 * Krok 1: Replace Nested Conditional with Guard Clauses - „po 30 dniach nic” sprawdzane na początku.
 *
 * <p>W start ta reguła nadpisywała wynik na końcu, więc żeby ją zrozumieć, trzeba było przeczytać całą metodę.
 * Guard clause zmienia jedną rzecz, którą łatwo przeoczyć: dla {@code paid == null} i ponad 30 dni start
 * zgłaszał {@link NullPointerException} (przy mnożeniu), a sam guard zwróciłby 0. Dlatego
 * {@code requireNonNull} stoi przed guardem - wyjątek należy do zachowania obserwowalnego (slajd 2.1).
 */
public class RefundPolicy implements RefundRules {
    static final BigDecimal HALF = new BigDecimal("0.5"), FEE = new BigDecimal("10.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundPolicy() {
    }

    @Override
    public BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
        Objects.requireNonNull(paid);
        if (daysSincePurchase > 30) {
            return BigDecimal.ZERO;
        }
        BigDecimal refund = paid;
        if (daysSincePurchase > 14) {
            refund = paid.multiply(HALF);
        }
        return refund.subtract(FEE).max(BigDecimal.ZERO);
    }
}
