package pl.training.workshop.m9.s03_boundedcontexts.step3;

import pl.training.workshop.m9.s03_boundedcontexts.CinemaApi;
import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.Repertoire;
import pl.training.workshop.m9.s03_boundedcontexts.step3.sales.Sales;
import pl.training.workshop.m9.s03_boundedcontexts.step3.settlement.Settlements;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): tabelę zna tylko repertuar, jej właściciel. Pozostałe konteksty dostają od niego
 * opublikowany {@code ScreeningDetails} i tłumaczą go na swój język we własnej warstwie antykorupcyjnej.
 *
 * <p>Mapa kontekstów zapisana w S03ContextMapTest: repertuar jest dostawcą, sprzedaż i rozliczenia odbiorcami.
 * Cena kroku: więcej klas i pole {@code guestVisit} w kontrakcie, które każdy odbiorca rozumie po swojemu.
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
