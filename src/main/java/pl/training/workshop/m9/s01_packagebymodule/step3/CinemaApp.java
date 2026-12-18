package pl.training.workshop.m9.s01_packagebymodule.step3;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step3.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step3.sales.Sales;

/**
 * Krok 3 (rozwiązanie): repozytoria i wewnętrzne rekordy tracą słowo {@code public}, a moduł sam tworzy
 * swoje wnętrze. {@code CinemaApp} łączy już tylko trzy publiczne klasy.
 *
 * <p>Granicy pilnują dwa mechanizmy: kompilator (widoczność pakietowa, więc z innego pakietu nie da się nawet
 * utworzyć {@code LoyaltyRepository}) i S01ArchitectureTest (lista dozwolonych typów obcych modułów, więc nowy import
 * wymaga zmiany testu). Pułapka: widoczność pakietowa w Javie nie obejmuje podpakietów. Gdy moduł urośnie
 * i podzieli się na podpakiety, zostanie tylko test albo JPMS.
 */
public final class CinemaApp implements CinemaApi {
    private final Repertoire repertoire = new Repertoire();
    private final Loyalty loyalty = new Loyalty();
    private final Sales sales = new Sales(repertoire, loyalty);

    @Override
    public String repertoire() {
        return repertoire.listing();
    }

    @Override
    public String sell(String screeningId, String email, int tickets) {
        return sales.sell(screeningId, email, tickets);
    }

    @Override
    public int points(String email) {
        return loyalty.points(email);
    }
}
