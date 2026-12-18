package pl.training.workshop.m6.s18_collectingparameter.step3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s18_collectingparameter.ReservationDraft;

/**
 * Krok 3: parametr zbierający dostaje własny, wąski typ {@link Warnings}.
 *
 * <p>Co się zmieniło względem kroku 2: typ parametru we wszystkich metodach {@code check...}
 * to {@code Warnings} zamiast {@code List<String>}, a składanie wyniku przeniosło się do
 * {@link Warnings#summary()} (Move Function). W walidatorze nie ma już ani separatora, ani
 * słowa "OK".
 *
 * <p>Co zostało bez zmian: wynik co do znaku. Właścicielem akumulatora jest nadal
 * {@link #validate} - tworzy go i oddaje wynik.
 *
 * <p>Nowa reguła to nowa metoda {@code checkXxx(..., Warnings)} i jedno wywołanie w
 * {@code validate}. Kiedy to przesada: przy dwóch, trzech regułach, które nigdy nie rosną,
 * lista z kroku 2 w zupełności wystarcza. Gdy reguły są czystymi funkcjami, alternatywą bez
 * stanu współdzielonego jest lista reguł zwracających ostrzeżenia i złożenie ich strumieniem.
 */
public final class ReservationValidator {
    public String validate(ReservationDraft draft) {
        Warnings warnings = new Warnings();
        checkEmail(draft.email(), warnings);
        checkSeats(draft.seats(), warnings);
        checkShowTime(draft, warnings);
        return warnings.summary();
    }

    private void checkEmail(String email, Warnings warnings) {
        if (email == null || email.isBlank()) {
            warnings.add("brak e-maila");
        } else if (!email.contains("@")) {
            warnings.add("niepoprawny e-mail: " + email);
        }
    }

    private void checkSeats(List<String> seats, Warnings warnings) {
        if (seats.isEmpty()) {
            warnings.add("brak miejsc");
            return;
        }
        Set<String> seen = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (String seat : seats) {
            if (!seen.add(seat) && reported.add(seat)) {
                warnings.add("miejsce " + seat + " zdublowane");
            }
        }
        if (seats.size() >= 10) {
            warnings.add("grupa 10+: zastosuj rabat grupowy");
        }
    }

    private void checkShowTime(ReservationDraft draft, Warnings warnings) {
        if (!draft.now().isBefore(draft.showStart())) {
            warnings.add("seans juz sie rozpoczal");
        }
    }
}
