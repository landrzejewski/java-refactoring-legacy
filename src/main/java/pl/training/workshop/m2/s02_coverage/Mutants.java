package pl.training.workshop.m2.s02_coverage;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Mutanty (stabilne): kopie RefundPolicy, każda z jednym celowym błędem. Test, który po takiej zmianie
 * nadal jest zielony, tego fragmentu tak naprawdę nie sprawdza. W projekcie robi to za nas np. PIT.
 */
public final class Mutants {
    private static final Money NO_LIMIT = Money.of("-1000000.00");

    private Mutants() {
    }

    public static Map<String, RefundPolicy> all() {
        Map<String, RefundPolicy> mutants = new LinkedHashMap<>();
        mutants.put("pełny zwrot dopiero od 25 h", policy(25, 0, 50, "3.00", Money.ZERO));
        mutants.put("zwrot także w chwili rozpoczęcia", policy(24, -1, 50, "3.00", Money.ZERO));
        mutants.put("40% zamiast 50%", policy(24, 0, 40, "3.00", Money.ZERO));
        mutants.put("bez potrącenia", policy(24, 0, 50, "0.00", Money.ZERO));
        mutants.put("ujemny zwrot", policy(24, 0, 50, "3.00", NO_LIMIT));
        return mutants;
    }

    private static RefundPolicy policy(int fullFrom, int nothingFrom, int percent, String fee, Money minimum) {
        return (hoursBefore, paid) -> {
            if (hoursBefore <= nothingFrom) {
                return Money.ZERO;
            }
            Money refund = hoursBefore < fullFrom ? paid.percent(percent) : paid;
            return refund.minus(Money.of(fee)).max(minimum);
        };
    }
}
