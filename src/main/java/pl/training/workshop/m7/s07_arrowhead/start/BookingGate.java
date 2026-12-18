package pl.training.workshop.m7.s07_arrowhead.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.BookingAttempt;

/**
 * Start: bramka rezerwacji w kształcie grotu strzały (Arrowhead).
 *
 * Co jest nie tak: pięć zagnieżdżonych if-ów, a główna ścieżka (BOOKED) leży na samym dnie,
 * na piątym poziomie wcięcia. Wynik jest niesiony w zmiennej result do końca metody, bo kod
 * trzyma się zasady jednego wyjścia. Żeby zobaczyć, kiedy wychodzi SOLD_OUT, trzeba złożyć
 * w głowie warunki z czterech poziomów.
 *
 * Pułapka dla refaktoryzującego: po drzewie if-ów jest jeszcze wpis do audytu, który
 * wykonuje się dla KAŻDEGO wyniku. Wczesny return wstawiony tu, w book(), by go pominął.
 * Druga pułapka: kolejność warunków to priorytet błędów. Dla próby, która narusza dwie reguły,
 * klient dostaje komunikat pierwszej z nich.
 */
public final class BookingGate {
    private final List<String> audit = new ArrayList<>();

    public String book(BookingAttempt attempt) {
        String result;
        if (attempt.screeningFound()) {
            if (attempt.salesOpen()) {
                if (!attempt.customerBlocked()) {
                    if (attempt.requestedSeats() > 0) {
                        if (attempt.requestedSeats() <= attempt.freeSeats()) {
                            result = "BOOKED";
                        } else {
                            result = "SOLD_OUT";
                        }
                    } else {
                        result = "NO_SEATS_REQUESTED";
                    }
                } else {
                    result = "CUSTOMER_BLOCKED";
                }
            } else {
                result = "SALES_CLOSED";
            }
        } else {
            result = "NO_SCREENING";
        }
        audit.add(attempt.email() + " -> " + result); // efekt na końcu: dotyczy KAŻDEJ ścieżki
        return result;
    }

    public List<String> audit() {
        return List.copyOf(audit);
    }
}
