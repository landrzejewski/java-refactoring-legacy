package pl.training.workshop.m8.s06_expand_contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Tabela klientów w pamięci, wspólna dla starej i nowej wersji aplikacji (wdrożenie stopniowe). Jedno
 * wywołanie {@link #insert} albo {@link #update} to jedno polecenie SQL, czyli jeden atomowy zapis wiersza.
 */
public final class CustomerTable {
    private final Set<String> columns = new LinkedHashSet<>(List.of("id", "name"));
    private final Map<String, Map<String, String>> rows = new TreeMap<>();
    private int writes;

    /** Migracja schematu: nowa kolumna dopuszczająca NULL. Ponowne dodanie tej samej kolumny nic nie zmienia. */
    public void addNullableColumn(String column) {
        columns.add(column);
    }

    public Set<String> columns() {
        return Set.copyOf(columns);
    }

    public void insert(String id, Map<String, String> values) {
        if (rows.containsKey(id)) {
            throw new IllegalArgumentException("duplicate id " + id);
        }
        checkColumns(values);
        Map<String, String> row = new HashMap<>(values);
        row.put("id", id);
        rows.put(id, row);
        writes++;
    }

    public void update(String id, Map<String, String> values) {
        if (!rows.containsKey(id)) {
            throw new IllegalArgumentException("unknown id " + id);
        }
        checkColumns(values);
        rows.get(id).putAll(values);
        writes++;
    }

    /** Kopia wiersza ze wszystkimi kolumnami schematu; brak wartości to {@code null}. */
    public Map<String, String> row(String id) {
        Map<String, String> copy = new HashMap<>();
        columns.forEach(column -> copy.put(column, rows.get(id).get(column)));
        return copy;
    }

    public List<String> ids() {
        return new ArrayList<>(rows.keySet());
    }

    /** Liczba poleceń zapisu od utworzenia tabeli. */
    public int writes() {
        return writes;
    }

    /** Pełna kopia danych, do porównań w testach (np. idempotentność uzupełniania). */
    public Map<String, Map<String, String>> snapshot() {
        Map<String, Map<String, String>> copy = new TreeMap<>();
        rows.keySet().forEach(id -> copy.put(id, row(id)));
        return copy;
    }

    private void checkColumns(Map<String, String> values) {
        for (String column : values.keySet()) {
            if (!columns.contains(column)) {
                throw new IllegalArgumentException("no column " + column);
            }
        }
    }
}
