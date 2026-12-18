package pl.training.workshop.m2.s02_coverage.step1;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: asercja zamiast samego wywołania.
 *
 * <p>Co się zmieniło względem start: wynik tego samego wywołania (0 godzin, 100.00) trafia do asercji
 * „po rozpoczęciu seansu nie ma zwrotu”.
 *
 * <p>Bez zmian: dane wejściowe, więc raport pokrycia jest identyczny (5/5 linii, 2/4 gałęzi). Raport
 * nie odróżnia tego testu od startowego, ale mutant „zwrot także w chwili rozpoczęcia” już tak:
 * wykryte mutanty rosną z 0 do 1 na 5.
 *
 * <p>Co zostaje: nikt nie sprawdził, co się dzieje, gdy warunki są fałszywe. To podpowiada krok 2.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        return checks.failures();
    }
}
