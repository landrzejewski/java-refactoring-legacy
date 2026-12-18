package pl.training.workshop.m2.s02_coverage;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Mutanty (stabilne): kopie RefundPolicy, każda z jednym celowym błędem. Test, który po takiej zmianie
 * nadal jest zielony, tego fragmentu tak naprawdę nie sprawdza. W projekcie robi to za nas np. PIT.
 *
 * <p>Wszystkie wersje powstają z jednego wzoru {@link #policy}, który liczy to samo co
 * {@link TracedRefundPolicy}, tylko w innej kolejności (najpierw „po rozpoczęciu”, potem procent).
 * Parametry {@code policy(24, 0, 50, "3.00", Money.ZERO)} dają regułę poprawną. Każdy mutant zmienia
 * dokładnie jeden parametr, tak jak narzędzie zmienia jeden operator albo jedną stałą:
 * <ul>
 *   <li>„od 25 h” odpowiada zamianie {@code <} na {@code <=} w warunku 24 godzin;</li>
 *   <li>„w chwili rozpoczęcia” odpowiada zamianie {@code <=} na {@code <} w warunku zera godzin;</li>
 *   <li>pozostałe zmieniają stałą: procent, potrącenie albo dolny limit kwoty.</li>
 * </ul>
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
        mutants.put("ujemny zwrot", policy(24, 0, 50, "3.00", NO_LIMIT)); // usunięte max(Money.ZERO)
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
