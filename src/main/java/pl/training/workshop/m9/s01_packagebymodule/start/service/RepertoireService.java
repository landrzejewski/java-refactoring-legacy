package pl.training.workshop.m9.s01_packagebymodule.start.service;

import java.util.stream.Collectors;

import pl.training.workshop.m9.s01_packagebymodule.start.repository.ScreeningRepository;

/** Repertuar: lista seansów dla ekranu kasy. Nie ma żadnej operacji zmieniającej miejsca, choć to jego dane. */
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
