package pl.training.workshop.m6.s18_collectingparameter.start;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s18_collectingparameter.ReservationDraft;

/**
 * Start: walidator szkicu rezerwacji - zwraca "OK" albo listę ostrzeżeń rozdzieloną "; ".
 *
 * <p>Zapach: wynik powstaje przez sklejanie napisów. Każda metoda pomocnicza zwraca fragment
 * zakończony separatorem {@code "; "}, {@code validate} skleja fragmenty, a na końcu obcina dwa
 * ostatnie znaki. Separator jest więc wpisany w sześciu miejscach, a obcinanie zakłada, że
 * każdy fragment kończy się dokładnie dwoma znakami separatora.
 *
 * <p>Dlaczego to boli: nowa reguła musi znać format całego wyniku. Wystarczy jeden fragment bez
 * {@code "; "} (albo z samym {@code ";"}), żeby obcinanie zjadło kawałek treści ostrzeżenia.
 * {@code checkSeats}, który może wykryć kilka problemów, sam skleja je w jeden fragment.
 * Zmiana separatora na nową linię to zmiana we wszystkich metodach.
 *
 * <p>Kontrakt do zachowania: treść ostrzeżeń, ich kolejność (e-mail, miejsca, czas seansu), to,
 * że zdublowane miejsce jest zgłaszane raz, oraz wynik "OK" przy braku ostrzeżeń.
 */
public final class ReservationValidator {
    public String validate(ReservationDraft draft) {
        String warnings = "";
        warnings += checkEmail(draft.email());
        warnings += checkSeats(draft.seats());
        if (!draft.now().isBefore(draft.showStart())) {
            warnings += "seans juz sie rozpoczal; ";
        }
        // obcina separator z ostatniego fragmentu - działa tylko, jeśli każdy fragment go ma
        return warnings.isEmpty() ? "OK" : warnings.substring(0, warnings.length() - 2);
    }

    private String checkEmail(String email) {
        if (email == null || email.isBlank()) {
            return "brak e-maila; "; // format wyniku (separator) znany w metodzie pomocniczej
        }
        if (!email.contains("@")) {
            return "niepoprawny e-mail: " + email + "; ";
        }
        return "";
    }

    private String checkSeats(List<String> seats) {
        if (seats.isEmpty()) {
            return "brak miejsc; ";
        }
        String result = ""; // drugie, lokalne sklejanie wewnątrz metody pomocniczej
        Set<String> seen = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (String seat : seats) {
            // drugie wystąpienie miejsca zgłaszamy raz, kolejne już nie
            if (!seen.add(seat) && reported.add(seat)) {
                result += "miejsce " + seat + " zdublowane; ";
            }
        }
        if (seats.size() >= 10) {
            result += "grupa 10+: zastosuj rabat grupowy; ";
        }
        return result;
    }
}
