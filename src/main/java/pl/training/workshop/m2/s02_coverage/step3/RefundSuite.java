package pl.training.workshop.m2.s02_coverage.step3;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): przypadki dobrane z reguł, a nie z raportu. Każda granica jest sprawdzona z obu stron,
 * a mała kwota pokazuje, że zwrot nie może być ujemny.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        checks.equal("godzinę wcześniej: połowa bez 3 zł",
                Money.of("47.00"), policy.refund(1, Money.of("100.00")));
        checks.equal("23 godziny wcześniej: połowa bez 3 zł",
                Money.of("47.00"), policy.refund(23, Money.of("100.00")));
        checks.equal("dokładnie 24 godziny wcześniej: całość bez 3 zł",
                Money.of("97.00"), policy.refund(24, Money.of("100.00")));
        checks.equal("zwrot nigdy nie jest ujemny",
                Money.of("0.00"), policy.refund(1, Money.of("4.00")));
        return checks.failures();
    }
}
