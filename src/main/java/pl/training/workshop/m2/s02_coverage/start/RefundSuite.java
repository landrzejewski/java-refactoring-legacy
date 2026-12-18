package pl.training.workshop.m2.s02_coverage.start;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Start: test napisany dla raportu. Jedno wywołanie przechodzi przez wszystkie linie, a brak asercji
 * sprawia, że nic nie może się nie udać.
 *
 * <p>Dla 0 godzin oba warunki w {@code TracedRefundPolicy} są prawdziwe, więc wykonuje się każda z pięciu
 * linii. Raport pokrycia linii pokaże 100%. Wynik metody jest jednak wyrzucany, więc zestaw przepuści
 * każdą wersję reguły, nawet całkiem błędną. Taki test powstaje zwykle wtedy, gdy zespół ma do spełnienia
 * próg pokrycia, a nie pytanie do sprawdzenia.
 *
 * <p>Gdzie patrzeć: policz na kartce, ile linii i gałęzi pokrywa to wywołanie, a potem przeczytaj
 * {@code Mutants} i zastanów się, który z błędów ten zestaw mógłby w ogóle zauważyć.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        policy.refund(0, Money.of("100.00")); // wynik wyrzucony: kod wykonany, nic nie sprawdzone
        return checks.failures();
    }
}
