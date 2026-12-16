package pl.training.workshop.exercise.m3.infra;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tabela wypożyczeń (symulowana w pamięci). */
public final class RentalTable {
    private final Map<String, RentalRow> rows = new LinkedHashMap<>();

    public void insert(RentalRow row) {
        if (rows.putIfAbsent(row.id(), row) != null) {
            throw new IllegalStateException("duplikat klucza: " + row.id());
        }
    }

    public void update(RentalRow row) {
        rows.replace(row.id(), row);
    }

    public RentalRow select(String id) {
        return rows.get(id);
    }

    public List<RentalRow> selectAll() {
        return List.copyOf(rows.values());
    }
}
