package pl.training.workshop.m6.s06_builder.step2;

import java.util.List;

/**
 * Krok 2: sala jako niemutowalny rekord.
 *
 * <p>Nie ma już {@code add}: seanse przychodzą w konstruktorze, a {@code List.copyOf}
 * odcina rekord od listy, którą wypełniał builder. Pusta sala nadal jest poprawna.
 */
public record Hall(String name, List<Screening> screenings) {
    public Hall {
        screenings = List.copyOf(screenings); // kopia: zmiany listy buildera nie dotkną sali
    }

    public String render() {
        StringBuilder text = new StringBuilder(name).append('\n');
        if (screenings.isEmpty()) {
            text.append("  (brak seansow)\n");
        }
        screenings.forEach(screening -> text.append(screening.render()));
        return text.toString();
    }
}
