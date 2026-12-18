package pl.training.workshop.m2.s02_coverage.step2;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: druga strona każdego warunku.
 *
 * <p>Co się zmieniło względem kroku 1: dochodzi przypadek „dwa dni wcześniej” (48 godzin), w którym oba
 * warunki są fałszywe. Tak zwykle wygląda praca „pod raport”: raport pokazał niewykonane gałęzie, więc
 * dopisujemy przypadek, który je wykona. Pokrycie gałęzi rośnie do 4/4.
 *
 * <p>Pułapka: komplet linii i gałęzi, a trzy z pięciu mutantów nadal przechodzą. 48 godzin leży daleko
 * od granicy 24, więc przesunięta granica przejdzie. Nikt też nie sprawdził wyniku linii z połową kwoty
 * (przy 0 godzinach nadpisuje go zero) ani zwrotu z małej kwoty.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        // nowy w tym kroku: oba warunki fałszywe, gałęzie 4/4
        checks.equal("dwa dni wcześniej: całość bez 3 zł",
                Money.of("97.00"), policy.refund(48, Money.of("100.00")));
        return checks.failures();
    }
}
