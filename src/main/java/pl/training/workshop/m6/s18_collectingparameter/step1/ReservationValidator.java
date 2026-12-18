package pl.training.workshop.m6.s18_collectingparameter.step1;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s18_collectingparameter.ReservationDraft;

/**
 * Krok 1: lista zamiast sklejania napisów - przygotowanie do Collecting Parameter.
 *
 * <p>Co się zmieniło: {@code checkEmail} i {@code checkSeats} zwracają {@code List<String>}
 * z ostrzeżeniami bez separatora. {@code validate} zbiera je w {@code ArrayList} i składa wynik
 * jednym {@code String.join("; ", ...)}. Obcinanie dwóch ostatnich znaków zniknęło.
 *
 * <p>Co zostało bez zmian: tekst wyniku co do znaku ({@code S18EquivalenceTest}).
 *
 * <p>Co zostaje na następny krok: każda metoda pomocnicza tworzy własną listę, a
 * {@code validate} przepisuje ją do swojej ({@code addAll}). Wyniki dalej "wędrują w górę"
 * przez wartości zwracane, zamiast trafiać od razu do jednego zbioru.
 */
public final class ReservationValidator {
    public String validate(ReservationDraft draft) {
        List<String> warnings = new ArrayList<>();
        warnings.addAll(checkEmail(draft.email()));
        warnings.addAll(checkSeats(draft.seats()));
        if (!draft.now().isBefore(draft.showStart())) {
            warnings.add("seans juz sie rozpoczal");
        }
        return warnings.isEmpty() ? "OK" : String.join("; ", warnings); // separator w jednym miejscu
    }

    private List<String> checkEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of("brak e-maila");
        }
        if (!email.contains("@")) {
            return List.of("niepoprawny e-mail: " + email);
        }
        return List.of();
    }

    private List<String> checkSeats(List<String> seats) {
        if (seats.isEmpty()) {
            return List.of("brak miejsc");
        }
        List<String> result = new ArrayList<>(); // lokalna lista - zniknie w kroku 2
        Set<String> seen = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (String seat : seats) {
            if (!seen.add(seat) && reported.add(seat)) {
                result.add("miejsce " + seat + " zdublowane");
            }
        }
        if (seats.size() >= 10) {
            result.add("grupa 10+: zastosuj rabat grupowy");
        }
        return result;
    }
}
