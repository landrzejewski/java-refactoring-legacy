package pl.training.workshop.m9.s03_boundedcontexts.step1;

import pl.training.workshop.m9.s03_boundedcontexts.CinemaApi;
import pl.training.workshop.m9.s03_boundedcontexts.step1.repertoire.Repertoire;
import pl.training.workshop.m9.s03_boundedcontexts.step1.sales.Sales;
import pl.training.workshop.m9.s03_boundedcontexts.step1.settlement.Settlements;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: sprzedaż i rozliczenia dostają własne modele ({@code PricedScreening}, {@code LicensedScreening})
 * z polami i regułami, których naprawdę używają (Extract Class i Move Method z wspólnego {@code Screening}).
 *
 * <p>Na razie oba powstają ze wspólnego {@code Screening}, więc krok jest mały: S03ContextMapTest nadal pokazuje,
 * że każdy moduł używa {@code model.Screening}. Repertuar nie zmienia się wcale.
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
