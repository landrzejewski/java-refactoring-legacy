package pl.training.workshop.m9.s01_packagebymodule.step1.repertoire;

import java.util.stream.Collectors;

/** Krok 1: przeniesione do modułu {@code repertoire} bez zmian. */
public final class RepertoireService {
    private final ScreeningRepository screenings;

    public RepertoireService(ScreeningRepository screenings) {
        this.screenings = screenings;
    }

    public String listing() {
        return screenings.all().stream()
                .map(s -> s.title() + " " + s.price() + " (" + s.freeSeats() + ")")
                .collect(Collectors.joining("; "));
    }
}
