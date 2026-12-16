package pl.training.workshop.m9.s01_packagebymodule.step2.repertoire;

import java.util.stream.Collectors;

/** Publiczne API modułu repertuaru. Tylko ten moduł zmienia liczbę wolnych miejsc. */
public final class Repertoire {
    private final ScreeningRepository screenings;

    public Repertoire(ScreeningRepository screenings) {
        this.screenings = screenings;
    }

    public String listing() {
        return screenings.all().stream()
                .map(s -> s.title() + " " + s.price() + " (" + s.freeSeats() + ")")
                .collect(Collectors.joining("; "));
    }

    /** Oferta seansu albo null, gdy takiego seansu nie ma. */
    public ScreeningOffer offer(String screeningId) {
        Screening screening = screenings.find(screeningId);
        return screening == null ? null
                : new ScreeningOffer(screening.title(), screening.price(), screening.freeSeats());
    }

    public void takeSeats(String screeningId, int seats) {
        Screening screening = screenings.find(screeningId);
        screenings.save(screening.withFreeSeats(screening.freeSeats() - seats));
    }
}
