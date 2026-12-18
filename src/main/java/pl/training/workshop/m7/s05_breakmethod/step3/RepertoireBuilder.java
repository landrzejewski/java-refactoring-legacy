package pl.training.workshop.m7.s05_breakmethod.step3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_breakmethod.Screening;

/**
 * Krok 3 (rozwiązanie): Extract Method dla renderowania i Rename zmiennych.
 *
 * Co się zmieniło: budowanie tekstu trafiło do render(), a zmienne w build() dostały nazwy
 * mówiące o stanie danych: copy -> validated, active -> ordered (Rename). build() opisuje
 * algorytm na jednym poziomie abstrakcji: sprawdź, uporządkuj, wypisz (Composed Method).
 *
 * Dlaczego nie Method Object jak w s02: etapy przekazują sobie po jednej wartości
 * (lista, lista, tekst), więc zwykłe ekstrakcje wystarczą. Gdyby etapy potrzebowały
 * różnych modeli danych (np. wiersz raportu zamiast Screening), następnym ruchem byłby Split Phase.
 */
public final class RepertoireBuilder {
    public String build(List<Screening> screenings) {
        List<Screening> validated = validateAndCopy(screenings);
        List<Screening> ordered = order(validated);
        return render(ordered);
    }

    /**
     * Etap 1: kontrola wejścia i kopia. Pętla przeniesiona dosłownie: List.copyOf rzuciłby
     * NullPointerException zamiast IllegalArgumentException z tym komunikatem.
     */
    private List<Screening> validateAndCopy(List<Screening> screenings) {
        List<Screening> copy = new ArrayList<>();
        for (Screening screening : screenings) {
            if (screening == null) {
                throw new IllegalArgumentException("screening must not be null");
            }
            copy.add(screening);
        }
        return copy;
    }

    /** Etap 2: pomija odwołane i sortuje NOWĄ listę, więc lista klienta zostaje nietknięta. */
    private List<Screening> order(List<Screening> screenings) {
        List<Screening> active = new ArrayList<>();
        for (Screening screening : screenings) {
            if (!screening.cancelled()) {
                active.add(screening);
            }
        }
        active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
        return active;
    }

    /** Etap 3: tekst repertuaru. Dostaje gotową, uporządkowaną listę i nic w niej nie zmienia. */
    private String render(List<Screening> screenings) {
        StringBuilder text = new StringBuilder("REPERTUAR\n");
        for (Screening screening : screenings) {
            text.append(screening.start()).append(' ').append(screening.title())
                    .append(" (").append(screening.format()).append("), sala ")
                    .append(screening.hall()).append('\n');
        }
        if (screenings.isEmpty()) {
            text.append("brak seansow\n");
        }
        return text.toString();
    }
}
