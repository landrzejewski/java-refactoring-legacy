package pl.training.workshop.m9.s03_boundedcontexts.start.settlement;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.start.model.Screening;
import pl.training.workshop.shared.Money;

/** Rozliczenia z dystrybutorem. Wybór tytułu z umowy jest tutaj, a stawka dystrybutora we wspólnym modelu. */
public final class Settlements {
    public String settle(String screeningId, Money revenue) {
        Screening screening = new Screening(ScreeningTable.find(screeningId));
        String title = screening.originalTitle() != null ? screening.originalTitle() : screening.title();
        return screening.distributor() + ": " + title + " " + revenue.percent(screening.distributorPercent());
    }
}
