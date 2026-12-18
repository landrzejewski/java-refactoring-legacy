package pl.training.workshop.m9.s04_aggregate.step3;

import java.util.HashMap;
import java.util.Map;

/**
 * Krok 3, optymistyczna blokada: wiersz ma numer wersji, a {@code save} udaje się tylko wtedy, gdy wersja
 * nie zmieniła się od odczytu (w SQL: UPDATE ... WHERE id = ? AND version = ?, w JPA pole z {@code @Version}).
 * Po udanym zapisie wersja rośnie o jeden.
 */
public final class ScreeningRepository {
    private record Row(Map<String, String> customerBySeat, int version) {
    }

    private static final Row EMPTY = new Row(Map.of(), 0);

    private final Map<String, Row> rows = new HashMap<>();

    public Screening find(String id) {
        Row row = rows.getOrDefault(id, EMPTY);
        return new Screening(id, row.customerBySeat(), row.version());
    }

    public void save(Screening screening) {
        int current = rows.getOrDefault(screening.id(), EMPTY).version();
        if (current != screening.version()) {
            throw new ConcurrentChange(screening.id());
        }
        rows.put(screening.id(), new Row(screening.customerBySeat(), current + 1));
    }
}
