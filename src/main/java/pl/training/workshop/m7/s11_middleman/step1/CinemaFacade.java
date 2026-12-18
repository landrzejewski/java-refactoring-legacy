package pl.training.workshop.m7.s11_middleman.step1;

import java.util.List;
import java.util.Objects;

import pl.training.workshop.m7.s11_middleman.Screening;
import pl.training.workshop.m7.s11_middleman.ScreeningCatalog;

/**
 * Pośrednik jako czysty forwarder (krok 1; w kroku 2 bez zmian, zostaje mu jeden klient).
 *
 * Krok 1: tłumaczenie "brak seansu -> 0" przenieśliśmy do jedynego klienta, który na nim
 * polega (SeatBadge). Teraz każda metoda deleguje 1:1, więc pośrednika można usunąć
 * bez utraty zachowania. Zmiana freeSeats() jest bezpieczna tylko dlatego, że
 * Find Usages pokazał jednego wywołującego.
 *
 * Krok 2: SeatBadge rozmawia już z katalogiem. Pośrednik został tylko dla DailyBoard.
 */
public final class CinemaFacade {
    private final ScreeningCatalog catalog;

    public CinemaFacade(ScreeningCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public String title(String id) {
        return catalog.title(id);
    }

    public String format(String id) {
        return catalog.format(id);
    }

    public int freeSeats(String id) {
        return catalog.freeSeats(id);
    }

    public List<Screening> screenings() {
        return catalog.all();
    }
}
