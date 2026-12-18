package pl.training.workshop.m9.s03_boundedcontexts.step2.repertoire;

import pl.training.workshop.m9.s03_boundedcontexts.ScreeningRow;
import pl.training.workshop.m9.s03_boundedcontexts.ScreeningTable;

/** Krok 2: repertuar też ma swój model i tłumaczy wiersz tabeli w metodzie {@code entry}. */
public final class Repertoire {
    public String poster(String screeningId) {
        return entry(ScreeningTable.find(screeningId)).poster();
    }

    private static ProgrammeEntry entry(ScreeningRow row) {
        return new ProgrammeEntry(row.title(), row.hall(), row.format(), row.special());
    }
}
