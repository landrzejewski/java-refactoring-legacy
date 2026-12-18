package pl.training.workshop.m9.s03_boundedcontexts.start;

import pl.training.workshop.m9.s03_boundedcontexts.CinemaApi;
import pl.training.workshop.m9.s03_boundedcontexts.start.repertoire.Repertoire;
import pl.training.workshop.m9.s03_boundedcontexts.start.sales.Sales;
import pl.training.workshop.m9.s03_boundedcontexts.start.settlement.Settlements;
import pl.training.workshop.shared.Money;

/**
 * Start: trzy moduły korzystają z jednej klasy {@code model.Screening}, więc każda jej zmiana dotyczy wszystkich
 * naraz. Gdzie patrzeć: metody {@code price}, {@code distributorPercent} i {@code isSpecial} we wspólnym modelu
 * oraz to, kto ich używa.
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
