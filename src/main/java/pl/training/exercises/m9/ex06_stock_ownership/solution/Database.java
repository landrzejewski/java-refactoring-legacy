package pl.training.exercises.m9.ex06_stock_ownership.solution;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Wspólna baza w pamięci. Tabele: {@code stock} (sku, name, on_hand) i {@code orders} (id, lines).
 * Właścicielem tabeli {@code stock} jest moduł {@code inventory}; inne moduły korzystają z jego interfejsu.
 */
public class Database {
    private final Map<String, Map<String, Map<String, Object>>> tables = new LinkedHashMap<>();

    public Database() {
        tables.put("stock", new LinkedHashMap<>());
        tables.put("orders", new LinkedHashMap<>());
    }

    public Map<String, Map<String, Object>> table(String name) {
        return tables.get(name);
    }
}
