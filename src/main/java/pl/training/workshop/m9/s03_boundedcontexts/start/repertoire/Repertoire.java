package pl.training.workshop.m9.s03_boundedcontexts.start.repertoire;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;
import pl.training.workshop.m9.s03_boundedcontexts.start.model.Screening;

public final class Repertoire {
    public String poster(String screeningId) {
        Screening screening = new Screening(ScreeningTable.find(screeningId));
        return screening.title() + ", " + screening.hall() + ", " + screening.format()
                + (screening.isSpecial() ? ", spotkanie z gościem" : "");
    }
}
