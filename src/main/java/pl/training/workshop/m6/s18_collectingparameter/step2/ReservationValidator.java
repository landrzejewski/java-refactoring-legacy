package pl.training.workshop.m6.s18_collectingparameter.step2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s18_collectingparameter.ReservationDraft;

/**
 * Krok 2: Move Accumulation to Collecting Parameter (Kerievsky, za K. Beckiem).
 *
 * <p>Co się zmieniło: metody {@code check...} przyjmują listę {@code warnings} jako dodatkowy
 * parametr i dopisują do niej, zamiast zwracać fragmenty. Zwracają {@code void}. Lokalna lista
 * w {@code checkSeats} zniknęła. Warunek czasu seansu wydzielono do {@code checkShowTime}
 * (Extract Method), żeby każda reguła miała tę samą postać.
 *
 * <p>Role: {@code warnings} to <b>parametr zbierający</b>. Jego właścicielem jest
 * {@link #validate}: tworzy go, przekazuje kolejnym regułom i decyduje o formacie wyniku.
 * Metody pomocnicze tylko dopisują.
 *
 * <p>Co zostało bez zmian: treść i kolejność ostrzeżeń. Kolejność wywołań {@code check...}
 * w {@code validate} jest częścią kontraktu.
 *
 * <p>Koszt i co zostaje na krok 3: parametr ma typ {@code List<String>}, więc metoda pomocnicza
 * może też wyczyścić listę, usunąć cudze ostrzeżenie albo je przestawić. Typ obiecuje więcej, niż
 * reguły potrzebują.
 */
public final class ReservationValidator {
    public String validate(ReservationDraft draft) {
        List<String> warnings = new ArrayList<>();
        checkEmail(draft.email(), warnings);
        checkSeats(draft.seats(), warnings);
        checkShowTime(draft, warnings);
        return warnings.isEmpty() ? "OK" : String.join("; ", warnings);
    }

    // reguła dopisuje do akumulatora wywołującego - nie zna separatora ani formatu wyniku
    private void checkEmail(String email, List<String> warnings) {
        if (email == null || email.isBlank()) {
            warnings.add("brak e-maila");
        } else if (!email.contains("@")) {
            warnings.add("niepoprawny e-mail: " + email);
        }
    }

    private void checkSeats(List<String> seats, List<String> warnings) {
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

    private void checkShowTime(ReservationDraft draft, List<String> warnings) {
        if (!draft.now().isBefore(draft.showStart())) {
            warnings.add("seans juz sie rozpoczal");
        }
    }
}
