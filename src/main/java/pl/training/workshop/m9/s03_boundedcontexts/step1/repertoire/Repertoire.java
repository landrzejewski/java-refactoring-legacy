package pl.training.workshop.m9.s03_boundedcontexts.step1.repertoire;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.step1.model.Screening;

/** Krok 1: bez zmian. Repertuar dostanie własny model w kroku 2. */
public final class Repertoire {
    public String poster(String screeningId) {
        Screening screening = new Screening(ScreeningTable.find(screeningId));
        return screening.title() + ", " + screening.hall() + ", " + screening.format()
                + (screening.isSpecial() ? ", spotkanie z gościem" : "");
    }
}
