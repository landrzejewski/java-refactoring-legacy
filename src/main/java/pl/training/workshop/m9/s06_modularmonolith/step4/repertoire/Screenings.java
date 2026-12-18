package pl.training.workshop.m9.s06_modularmonolith.step4.repertoire;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Krok 4: publiczne API repertuaru. Klasa {@code Screening} z mutowalnym stanem nie wychodzi poza ten pakiet,
 * a zmiany miejsc idą przez operacje z identyfikatorem seansu.
 *
 * <p>Kompromis: {@code refusal} i {@code takeSeats} to dwa osobne wywołania, a {@code takeSeats} nie sprawdza
 * reguł ponownie. W jednym wątku to bezpieczne. Przy równoległej sprzedaży sprawdzenie i zmiana muszą być jedną
 * operacją na agregacie seansu, z kontrolą wersji (scena s04).
 */
public final class Screenings {
    private final Map<String, Screening> screenings = new LinkedHashMap<>();

    public void add(String id, String title, int format,
            LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        screenings.put(id, new Screening(title, format, start, rows, seatsPerRow, vipFromRow));
    }

    /** Opis seansu albo null, gdy go nie ma. */
    public ScreeningInfo find(String screeningId) {
        Screening screening = screenings.get(screeningId);
        return screening == null ? null : screening.info();
    }

    public String refusal(String screeningId, String[] seats) {
        return screenings.get(screeningId).refusal(seats);
    }

    public void takeSeats(String screeningId, String[] seats) {
        screenings.get(screeningId).take(seats);
    }

    public void releaseSeats(String screeningId, String[] seats) {
        screenings.get(screeningId).release(seats);
    }

    public List<String> freeSeats(String screeningId) {
        return screenings.get(screeningId).freeSeats();
    }
}
