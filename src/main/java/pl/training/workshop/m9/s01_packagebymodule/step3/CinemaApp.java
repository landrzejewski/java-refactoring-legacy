package pl.training.workshop.m9.s01_packagebymodule.step3;

import pl.training.workshop.m9.s01_packagebymodule.CinemaApi;
import pl.training.workshop.m9.s01_packagebymodule.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s01_packagebymodule.step3.repertoire.Repertoire;
import pl.training.workshop.m9.s01_packagebymodule.step3.sales.Sales;

/**
 * Krok 3 (rozwiązanie): repozytoria i wewnętrzne rekordy są widoczne tylko w swoim pakiecie, a moduł sam
 * tworzy swoje wnętrze. Granicy pilnuje kompilator, a listy dozwolonych zależności - test architektury.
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
