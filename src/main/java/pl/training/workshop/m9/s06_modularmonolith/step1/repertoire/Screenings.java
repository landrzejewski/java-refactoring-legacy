package pl.training.workshop.m9.s06_modularmonolith.step1.repertoire;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m9.s06_modularmonolith.step1.LegacyDb;

/**
 * Krok 1: repertuar jako moduł. Metody {@code add} i {@code freeSeats} przeniesione z fasady bez zmian.
 * Seans to nadal tablica {@code Object[]} we wspólnej bazie, którą czytają też sprzedaż i raporty.
 */
public final class Screenings {
    public void add(String id, String title, int format,
            LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        LegacyDb.SCREENINGS.put(id, new Object[] {title, format, start, rows,
                seatsPerRow, vipFromRow, new HashSet<String>()});
    }

    public List<String> freeSeats(String screeningId) {
        Object[] s = LegacyDb.SCREENINGS.get(screeningId);
        List<String> free = new ArrayList<>();
        @SuppressWarnings("unchecked")
        Set<String> taken = (Set<String>) s[6];
        for (int r = 1; r <= (Integer) s[3]; r++) {
            for (int c = 0; c < (Integer) s[4]; c++) {
                String seat = "" + (char) ('A' + c) + r;
                if (!taken.contains(seat)) {
                    free.add(seat);
                }
            }
        }
        return free;
    }
}
