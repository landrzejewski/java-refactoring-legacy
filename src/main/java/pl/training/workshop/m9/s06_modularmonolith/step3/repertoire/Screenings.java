package pl.training.workshop.m9.s06_modularmonolith.step3.repertoire;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Właściciel danych o seansach. Nikt inny nie ma dostępu do tej mapy. */
public final class Screenings {
    private final Map<String, Screening> screenings = new LinkedHashMap<>();

    public void add(String id, String title, int format,
            LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        screenings.put(id, new Screening(title, format, start, rows, seatsPerRow, vipFromRow));
    }

    /** Seans albo null, gdy go nie ma. */
    public Screening find(String screeningId) {
        return screenings.get(screeningId);
    }

    public List<String> freeSeats(String screeningId) {
        return screenings.get(screeningId).freeSeats();
    }
}
