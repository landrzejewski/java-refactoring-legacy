package pl.training.workshop.m9.s03_boundedcontexts.step3;

import pl.training.workshop.m9.s03_boundedcontexts.CinemaApi;
import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.Repertoire;
import pl.training.workshop.m9.s03_boundedcontexts.step3.sales.Sales;
import pl.training.workshop.m9.s03_boundedcontexts.step3.settlement.Settlements;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): tabelę zna tylko repertuar, jej właściciel. Pozostałe konteksty dostają od niego
 * opublikowany ScreeningDetails i tłumaczą go na swój język we własnej warstwie antykorupcyjnej.
 */
public final class CinemaApp implements CinemaApi {
    private final Repertoire repertoire = new Repertoire();
    private final Sales sales = new Sales(repertoire);
    private final Settlements settlements = new Settlements(repertoire);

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
