package pl.training.workshop.m8.s03_parallelrun;

import java.time.LocalTime;

/**
 * Stabilny kontrakt sceny: pytanie o cenę jednego biletu - to samo wejście dostają obie
 * implementacje w cieniu. Własny {@code toString} daje czytelny opis zapytania w raporcie
 * rozbieżności, np. {@code "3D CHILD 10:30 rzad 3"}.
 *
 * @param format 2D, 3D, IMAX (inne formaty legacy wycenia na 0.00)
 * @param type   NORMAL, STUDENT, SENIOR, CHILD
 * @param row    rząd miejsca (10 i dalej to VIP)
 */
public record TicketQuery(String format, String type, LocalTime start, int row) {
    @Override
    public String toString() {
        return format + " " + type + " " + start + " rzad " + row;
    }
}
