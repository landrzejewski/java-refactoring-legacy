package pl.training.workshop.m7.s05_breakmethod.start;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m7.s05_breakmethod.Screening;

/**
 * Start: build() składa tekst repertuaru dnia w jednej metodzie.
 *
 * Co jest nie tak: metoda miesza trzy poziomy szczegółowości. Najpierw kontroluje wejście
 * (null w liście) i robi kopię, potem porządkuje seanse (pomija odwołane, sortuje po godzinie
 * i tytule), na końcu skleja tekst znak po znaku. Żeby zobaczyć, CO robi metoda, trzeba
 * przeczytać, JAK robi każdą z tych rzeczy.
 *
 * Dlaczego to boli: zmiana formatu wiersza wymaga czytania kodu walidacji i sortowania.
 * Łatwo też "przy okazji" posortować listę klienta zamiast kopii albo zamienić pętlę
 * kopiującą na List.copyOf i zmienić wyjątek dla null.
 *
 * Gdzie patrzeć: ile wartości przechodzi z jednego etapu do następnego?
 */
public final class RepertoireBuilder {
    public String build(List<Screening> screenings) {
        List<Screening> copy = new ArrayList<>();
        for (Screening screening : screenings) {
            if (screening == null) {
                throw new IllegalArgumentException("screening must not be null");
            }
            copy.add(screening);
        }
        List<Screening> active = new ArrayList<>();
        for (Screening screening : copy) {
            if (!screening.cancelled()) {
                active.add(screening);
            }
        }
        active.sort(Comparator.comparing(Screening::start).thenComparing(Screening::title));
        StringBuilder text = new StringBuilder("REPERTUAR\n");
        for (Screening screening : active) {
            text.append(screening.start()).append(' ').append(screening.title())
                    .append(" (").append(screening.format()).append("), sala ")
                    .append(screening.hall()).append('\n');
        }
        if (active.isEmpty()) {
            text.append("brak seansow\n");
        }
        return text.toString();
    }
}
