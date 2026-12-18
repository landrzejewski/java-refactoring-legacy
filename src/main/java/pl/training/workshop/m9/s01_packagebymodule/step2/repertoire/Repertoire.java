package pl.training.workshop.m9.s01_packagebymodule.step2.repertoire;

import java.util.stream.Collectors;

/**
 * Krok 2: publiczne API repertuaru (dawny {@code RepertoireService}). Dochodzą operacje, których potrzebuje
 * sprzedaż: {@code offer} (odczyt) i {@code takeSeats} (zmiana). Tylko ten moduł zmienia liczbę wolnych miejsc.
 *
 * <p>Kompromis: sprawdzenie „czy wystarczy miejsc” zostało w sprzedaży, a {@code takeSeats} ufa wołającemu.
 * W jednym wątku to bezpieczne. Gdy sprzedaży będzie kilka naraz, sprawdzenie i zmiana powinny trafić do jednej
 * operacji właściciela (zobacz agregat w scenie s04).
 */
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

    /** Zajmuje miejsca. Nie sprawdza, czy wystarczy: robi to sprzedaż przed wywołaniem. */
    public void takeSeats(String screeningId, int seats) {
        Screening screening = screenings.find(screeningId);
        screenings.save(screening.withFreeSeats(screening.freeSeats() - seats));
    }
}
