package pl.training.workshop.m2.s02_coverage.step2;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/** Krok 2: raport pokazał niewykonane gałęzie, więc dochodzi przypadek, w którym oba warunki są fałszywe. */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        checks.equal("dwa dni wcześniej: całość bez 3 zł",
                Money.of("97.00"), policy.refund(48, Money.of("100.00")));
        return checks.failures();
    }
}
