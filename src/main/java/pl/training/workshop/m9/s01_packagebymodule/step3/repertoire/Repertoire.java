package pl.training.workshop.m9.s01_packagebymodule.step3.repertoire;

import java.util.stream.Collectors;

/**
 * Krok 3: jedyna publiczna klasa repertuaru (poza opublikowanym {@link ScreeningOffer}). Sama tworzy
 * swoje repozytorium. Kompromis z kroku 2 zostaje: {@code takeSeats} nie sprawdza, czy wystarczy miejsc.
 */
public final class Repertoire {
    private final ScreeningRepository screenings = new ScreeningRepository();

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

    /** Zajmuje miejsca. Nie sprawdza, czy wystarczy: robi to sprzedaż przed wywołaniem. */
    public void takeSeats(String screeningId, int seats) {
        Screening screening = screenings.find(screeningId);
        screenings.save(screening.withFreeSeats(screening.freeSeats() - seats));
    }
}
