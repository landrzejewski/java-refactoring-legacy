package pl.training.workshop.m7.s07_arrowhead.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s07_arrowhead.BookingAttempt;

/**
 * Krok 1: Extract Method - decyzję (cały grot) oddzielamy od efektu.
 *
 * Co się zmieniło: drzewo if-ów trafiło dosłownie do prywatnej decide(), a book() woła ją,
 * zapisuje audyt i zwraca wynik.
 *
 * Dlaczego najpierw to: od teraz wczesne return w decide() nie ominą audytu, bo audyt
 * zostaje w metodzie wywołującej. Bez tego kroku spłaszczanie byłoby niebezpieczne.
 * Bez zmian: wyniki, priorytet warunków i wpisy audytu.
 */
public final class BookingGate {
    private final List<String> audit = new ArrayList<>();

    public String book(BookingAttempt attempt) {
        String result = decide(attempt);
        audit.add(attempt.email() + " -> " + result); // efekt na końcu: dotyczy KAŻDEJ ścieżki
        return result;
    }

    private String decide(BookingAttempt attempt) {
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
        return result;
    }

    public List<String> audit() {
        return List.copyOf(audit);
    }
}
