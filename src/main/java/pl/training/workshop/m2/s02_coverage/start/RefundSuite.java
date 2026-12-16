package pl.training.workshop.m2.s02_coverage.start;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Start: test napisany dla raportu. Jedno wywołanie przechodzi przez wszystkie linie, a brak asercji
 * sprawia, że nic nie może się nie udać.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        policy.refund(0, Money.of("100.00"));
        return checks.failures();
    }
}
