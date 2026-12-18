package pl.training.workshop.m9.s03_boundedcontexts.step3.sales;

import pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire.Repertoire;

/** Krok 3: sprzedaż pyta repertuar o {@code details} i oddaje wynik tłumaczowi. Nie zna kolumn tabeli. */
public final class Sales {
    private final Repertoire repertoire;

    public Sales(Repertoire repertoire) {
        this.repertoire = repertoire;
    }

    public String ticketPrice(String screeningId, int row) {
        return ScreeningTranslator.toPriced(repertoire.details(screeningId)).priceFor(row).toString();
    }
}
