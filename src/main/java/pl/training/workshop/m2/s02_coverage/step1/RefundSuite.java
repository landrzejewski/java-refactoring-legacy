package pl.training.workshop.m2.s02_coverage.step1;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/** Krok 1: to samo wywołanie z asercją. Pokrycie się nie zmienia, ale test zaczyna cokolwiek sprawdzać. */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        return checks.failures();
    }
}
