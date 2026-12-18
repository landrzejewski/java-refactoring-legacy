package pl.training.exercises.m8.ex06_price_json;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Tabela produktów w pamięci, wspólna dla starej i nowej wersji aplikacji. Kolumna {@code price} zawiera JSON.
 * Jedno wywołanie {@link #insert} albo {@link #update} to jeden atomowy zapis wiersza.
 */
public final class ProductTable {
    private final Set<String> columns = new LinkedHashSet<>(List.of("sku", "price"));
    private final Map<String, Map<String, String>> rows = new TreeMap<>();
    private int writes;

    public void addNullableColumn(String column) {
        columns.add(column);
    }

    public boolean hasRow(String sku) {
        return rows.containsKey(sku);
    }

    public void insert(String sku, Map<String, String> values) {
        if (rows.containsKey(sku)) {
            throw new IllegalArgumentException("duplicate sku " + sku);
        }
        check(values);
        Map<String, String> row = new HashMap<>(values);
        row.put("sku", sku);
        rows.put(sku, row);
        writes++;
    }

    public void update(String sku, Map<String, String> values) {
        if (!rows.containsKey(sku)) {
            throw new IllegalArgumentException("unknown sku " + sku);
        }
        check(values);
        rows.get(sku).putAll(values);
        writes++;
    }

    public Map<String, String> row(String sku) {
        Map<String, String> copy = new HashMap<>();
        columns.forEach(column -> copy.put(column, rows.get(sku).get(column)));
        return copy;
    }

    public List<String> skus() {
        return new ArrayList<>(rows.keySet());
    }

    public int writes() {
        return writes;
    }

    public Map<String, Map<String, String>> snapshot() {
        Map<String, Map<String, String>> copy = new TreeMap<>();
        rows.keySet().forEach(sku -> copy.put(sku, row(sku)));
        return copy;
    }

    private void check(Map<String, String> values) {
        values.keySet().forEach(column -> {
            if (!columns.contains(column)) {
                throw new IllegalArgumentException("no column " + column);
            }
        });
    }
}
