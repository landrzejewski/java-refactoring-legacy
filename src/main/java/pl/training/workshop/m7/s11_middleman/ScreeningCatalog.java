package pl.training.workshop.m7.s11_middleman;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Stabilny kontrakt sceny: właściwy dostawca danych o seansach (delegat pośrednika).
 *
 * Dla nieznanego identyfikatora każda metoda rzuca NoSuchElementException("brak seansu ...").
 * To zachowanie katalogu się nie zmienia; zmienia się tylko to, kto z niego korzysta.
 */
public final class ScreeningCatalog {
    private final Map<String, Screening> screenings = new LinkedHashMap<>();

    public ScreeningCatalog(List<Screening> screenings) {
        screenings.forEach(screening -> this.screenings.put(screening.id(), screening));
    }

    public String title(String id) {
        return find(id).title();
    }

    public String format(String id) {
        return find(id).format();
    }

    public int freeSeats(String id) {
        return find(id).freeSeats();
    }

    public List<Screening> all() {
        return List.copyOf(screenings.values());
    }

    private Screening find(String id) {
        Screening screening = screenings.get(id);
        if (screening == null) {
            throw new NoSuchElementException("brak seansu " + id);
        }
        return screening;
    }
}
