package pl.training.workshop.m2.s06_coverage_mutation.start;

import java.math.BigDecimal;

import pl.training.workshop.m2.s06_coverage_mutation.RefundRules;

/**
 * Start: dokładnie kod ze slajdu 2.6 („Wykonanie kodu a sprawdzenie wyniku”). Dodane są tylko modyfikatory
 * {@code public} i interfejs kontraktu.
 *
 * <p>Reguła: do 14 dni pełna kwota minus opłata 10.00; od 15 dni połowa minus opłata; nie mniej niż 0;
 * po 30 dniach nic. Uwaga na skalę wyniku: {@code paid.multiply(HALF)} ma trzy miejsca po przecinku
 * (50.000), a {@code BigDecimal.ZERO} zero miejsc - test porównujący {@code equals} widzi tę różnicę.
 */
public class RefundPolicy implements RefundRules {
    static final BigDecimal HALF = new BigDecimal("0.5"), FEE = new BigDecimal("10.00");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundPolicy() {
    }

    @Override
    public BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
        BigDecimal refund = paid;
        if (daysSincePurchase > 14) { refund = paid.multiply(HALF); }
        refund = refund.subtract(FEE).max(BigDecimal.ZERO);
        if (daysSincePurchase > 30) { refund = BigDecimal.ZERO; }
        return refund;
    }
}
