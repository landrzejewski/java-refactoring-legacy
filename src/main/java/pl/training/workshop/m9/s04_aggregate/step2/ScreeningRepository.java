package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.HashMap;
import java.util.Map;

/** Jak baza danych: find oddaje kopię, a save zapisuje cały agregat. Wygrywa ostatni zapis. */
public final class ScreeningRepository {
    private final Map<String, Map<String, String>> rows = new HashMap<>();

    public Screening find(String id) {
        return new Screening(id, rows.getOrDefault(id, Map.of()));
    }

    public void save(Screening screening) {
        rows.put(screening.id(), screening.customerBySeat());
    }
}
