package pl.training.workshop.m9.s01_packagebymodule.step1.repertoire;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/** Krok 1: przeniesione do modułu {@code repertoire} bez zmian. Sprzedaż nadal zapisuje tu wolne miejsca. */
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
