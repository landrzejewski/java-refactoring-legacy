package pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;

/** Krok 3: właściciel tabeli {@code screenings}. Innym modułom oddaje tylko {@code ScreeningDetails}. */
public final class Repertoire {
    public String poster(String screeningId) {
        return entry(ScreeningTable.find(screeningId)).poster();
    }

    /** Język opublikowany dla innych kontekstów. Tu flaga special dostaje nazwę guestVisit. */
    public ScreeningDetails details(String screeningId) {
        ScreeningRow row = ScreeningTable.find(screeningId);
        return new ScreeningDetails(row.title(), row.originalTitle(), row.format(), row.vipFromRow(),
                row.distributor(), row.week(), row.special());
    }

    private static ProgrammeEntry entry(ScreeningRow row) {
        return new ProgrammeEntry(row.title(), row.hall(), row.format(), row.special());
    }
}
