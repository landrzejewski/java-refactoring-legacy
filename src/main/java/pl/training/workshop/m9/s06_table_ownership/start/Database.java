package pl.training.workshop.m9.s06_table_ownership.start;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jedna baza danych w pamięci: tabela to mapa wierszy, wiersz to mapa kolumn.
 * Każdy moduł może czytać i zmieniać każdą tabelę - to baza integracyjna (Integration Database, slajd 9.6).
 *
 * <p>Tabele: {@code orders} (id, customer_id, total, status: N nowe, P opłacone kartą, L opłacone punktami)
 * i {@code loyalty_points} (customer_id, balance).
 */
public class Database {
    private final Map<String, Map<String, Map<String, Object>>> tables = new LinkedHashMap<>();

    public Database() {
        tables.put("orders", new LinkedHashMap<>());
        tables.put("loyalty_points", new LinkedHashMap<>());
    }

    public Map<String, Map<String, Object>> table(String name) {
        return tables.get(name);
    }
}
