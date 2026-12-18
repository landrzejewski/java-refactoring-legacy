package pl.training.workshop.m9.s03_boundedcontexts.step2;

import pl.training.workshop.m9.s03_boundedcontexts.CinemaApi;
import pl.training.workshop.m9.s03_boundedcontexts.step2.repertoire.Repertoire;
import pl.training.workshop.m9.s03_boundedcontexts.step2.sales.Sales;
import pl.training.workshop.m9.s03_boundedcontexts.step2.settlement.Settlements;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: każdy moduł sam czyta ze wspólnej tabeli te kolumny, których potrzebuje, i od razu tworzy własny model.
 * Nikt nie używa już wspólnej klasy {@code Screening}, więc znika razem z pakietem {@code model} (Safe Delete).
 *
 * <p>Stan przejściowy: modele są niezależne, ale tabelę czytają wszystkie trzy moduły, czyli tabela nie ma
 * właściciela (problem ze sceny s02). Krok 3 to naprawia.
 */
public final class CinemaApp implements CinemaApi {
    private final Repertoire repertoire = new Repertoire();
    private final Sales sales = new Sales();
    private final Settlements settlements = new Settlements();

    @Override
    public String poster(String screeningId) {
        return repertoire.poster(screeningId);
    }

    @Override
    public String ticketPrice(String screeningId, int row) {
        return sales.ticketPrice(screeningId, row);
    }

    @Override
    public String settle(String screeningId, String revenue) {
        return settlements.settle(screeningId, Money.of(revenue));
    }
}
