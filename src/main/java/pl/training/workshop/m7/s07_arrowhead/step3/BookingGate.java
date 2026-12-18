package pl.training.workshop.m7.s07_arrowhead.step3;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.BookingAttempt;

/**
 * Krok 3 (rozwiązanie): pozostałe poziomy spłaszczone do guard clauses.
 *
 * Co się zmieniło: każdy przypadek szczególny ma własną linię i od razu zwraca wynik,
 * zmienna result zniknęła z decide(), a BOOKED stoi na końcu, bez wcięć.
 *
 * Bez zmian: kolejność warunków jest identyczna jak w start, więc priorytet błędów
 * zachowany (np. zablokowany klient z zerową liczbą miejsc dostaje CUSTOMER_BLOCKED).
 * Odwrócone warunki: "requestedSeats() > 0" stało się "<= 0", a "<= freeSeats()" stało się
 * "> freeSeats()" - granica "dokładnie tyle wolnych" nadal daje BOOKED.
 */
public final class BookingGate {
    private final List<String> audit = new ArrayList<>();

    public String book(BookingAttempt attempt) {
        String result = decide(attempt);
        audit.add(attempt.email() + " -> " + result); // efekt na końcu: dotyczy KAŻDEJ ścieżki
        return result;
    }

    private String decide(BookingAttempt attempt) {
        if (!attempt.screeningFound()) {
            return "NO_SCREENING";
        }
        if (!attempt.salesOpen()) {
            return "SALES_CLOSED";
        }
        if (attempt.customerBlocked()) {
            return "CUSTOMER_BLOCKED";
        }
        if (attempt.requestedSeats() <= 0) {
            return "NO_SEATS_REQUESTED";
        }
        if (attempt.requestedSeats() > attempt.freeSeats()) { // zaprzeczenie "<=": równość nadal daje BOOKED
            return "SOLD_OUT";
        }
        return "BOOKED";
    }

    public List<String> audit() {
        return List.copyOf(audit);
    }
}
