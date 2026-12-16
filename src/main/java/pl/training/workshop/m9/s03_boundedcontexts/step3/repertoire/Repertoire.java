package pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;

/** Właściciel tabeli screenings. Innym modułom oddaje tylko ScreeningDetails. */
public final class Repertoire {
    public String poster(String screeningId) {
        return entry(ScreeningTable.find(screeningId)).poster();
    }

    public ScreeningDetails details(String screeningId) {
        ScreeningRow row = ScreeningTable.find(screeningId);
        return new ScreeningDetails(row.title(), row.originalTitle(), row.format(), row.vipFromRow(),
                row.distributor(), row.week(), row.special());
    }

    private static ProgrammeEntry entry(ScreeningRow row) {
        return new ProgrammeEntry(row.title(), row.hall(), row.format(), row.special());
    }
}
