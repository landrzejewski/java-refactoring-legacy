package pl.training.workshop.m7.s07_arrowhead;

/**
 * Stabilny kontrakt sceny: próba rezerwacji z wynikami wcześniejszych sprawdzeń.
 *
 * Pola logiczne i liczby miejsc pozwalają testowi ustawić każdą kombinację warunków,
 * także taką, która narusza kilka reguł naraz (sprawdza priorytet błędów).
 */
public record BookingAttempt(String email, boolean screeningFound, boolean salesOpen,
        boolean customerBlocked, int requestedSeats, int freeSeats) {
}
