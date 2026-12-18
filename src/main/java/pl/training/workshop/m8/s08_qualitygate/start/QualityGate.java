package pl.training.workshop.m8.s08_qualitygate.start;

import java.util.List;

import pl.training.workshop.m8.s08_qualitygate.GateInput;

/**
 * Start: "bramka jakości" to lista kontrolna w wiki i dobra wola.
 * <p>
 * Co jest nie tak: metoda {@code evaluate} niczego nie sprawdza, więc przepuszcza wszystko,
 * także próbkę {@code sample/dirty} pełną problemów. Zielony wynik daje fałszywe poczucie
 * bezpieczeństwa - gorsze niż brak bramki, bo nikt już nie patrzy sam.
 * <p>
 * Lista kontrolna, którą zespół "stosuje":
 * <ul>
 *   <li>testy zielone</li>
 *   <li>brak ostrzeżeń kompilatora</li>
 *   <li>brak TODO i System.out w domenie</li>
 *   <li>kluczowa klasa pokryta testem</li>
 * </ul>
 * Każdy punkt da się sprawdzić automatycznie, a wynik powinien wskazywać miejsce problemu.
 */
public final class QualityGate {
    /** Lista wyników bramki; pusta lista = bramka przepuszcza zmianę. */
    public List<String> evaluate(GateInput input) {
        return List.of(); // lista kontrolna istnieje tylko w komentarzu
    }

    public boolean passes(GateInput input) {
        return evaluate(input).isEmpty();
    }
}
