package pl.training.workshop.m7.s11_middleman.start;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import pl.training.workshop.m7.s11_middleman.Screening;
import pl.training.workshop.m7.s11_middleman.ScreeningCatalog;

/**
 * Start: pośrednik (Middle Man) między klientami a ScreeningCatalog.
 *
 * Co jest nie tak: trzy z czterech metod tylko przekazują wywołanie dalej z tymi samymi
 * argumentami. Każda nowa operacja katalogu wymaga nowej metody tutaj, a czytelnik musi
 * przejść przez dwie klasy, żeby zobaczyć, skąd biorą się dane.
 *
 * Pułapka: "prawie" każda. freeSeats() po cichu tłumaczy "brak seansu" na 0. Zanim usuniesz
 * pośrednika, sprawdź, co naprawdę robi: autoryzacja, logi, transakcje, cache, tłumaczenie
 * błędów. Takie zadanie trzeba przenieść albo świadomie porzucić w osobnej zmianie.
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
        try {
            return catalog.freeSeats(id);
        } catch (NoSuchElementException e) {
            return 0; // jedyne zachowanie, które pośrednik wnosi: nieznany seans = 0 wolnych
        }
    }

    public List<Screening> screenings() {
        return catalog.all();
    }
}
