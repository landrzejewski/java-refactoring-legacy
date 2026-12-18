package pl.training.workshop.m9.s01_packagebymodule.start.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s01_packagebymodule.start.model.Screening;
import pl.training.workshop.shared.Money;

/**
 * Seanse z danymi startowymi. Publiczne {@code find} i {@code save} pozwalają każdemu serwisowi zmienić liczbę
 * wolnych miejsc bez pytania repertuaru.
 */
public final class ScreeningRepository {
    private final Map<String, Screening> rows = new LinkedHashMap<>();

    public ScreeningRepository() {
        save(new Screening("S1", "Diuna", Money.of("40.00"), 12));
        save(new Screening("S2", "Amator", Money.of("25.00"), 3));
    }

    public Screening find(String id) {
        return rows.get(id);
    }

    public Collection<Screening> all() {
        return rows.values();
    }

    public void save(Screening screening) {
        rows.put(screening.id(), screening);
    }
}
