package pl.training.workshop.m7.s07_arrowhead.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.BookingAttempt;

/**
 * Krok 2: odwrócenie najbardziej zewnętrznego warunku (pierwsza guard clause).
 *
 * Co się zmieniło: "brak seansu" zwracamy od razu na początku decide(), więc zniknął jeden
 * poziom wcięcia i jeden else. Warunek odwracamy operacją IDE (Invert If Condition),
 * a nie ręcznie, żeby nie pomylić się na granicy.
 *
 * Dlaczego po jednym poziomie: test po każdym odwróconym warunku mówi dokładnie,
 * który ruch coś zepsuł. Pozostałe poziomy spłaszczamy w kroku 3.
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
        String result;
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
        return result;
    }

    public List<String> audit() {
        return List.copyOf(audit);
    }
}
