package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.HashMap;
import java.util.Map;

/**
 * Krok 2: jak baza danych: {@code find} oddaje kopię, a {@code save} zapisuje cały agregat. Wygrywa ostatni
 * zapis, bo nic nie sprawdza, czy stan w bazie zmienił się od odczytu.
 */
public final class ScreeningRepository {
    private final Map<String, Map<String, String>> rows = new HashMap<>();

    public Screening find(String id) {
        return new Screening(id, rows.getOrDefault(id, Map.of()));
    }

    public void save(Screening screening) {
        rows.put(screening.id(), screening.customerBySeat());
    }
}
