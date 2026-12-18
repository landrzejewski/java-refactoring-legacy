package pl.training.exercises.m9.ex00_coupling_map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Wspólna baza danych sklepu w pamięci: tabela to mapa wierszy, wiersz to mapa kolumn.
 * Leży w pakiecie ćwiczenia, bo nie zmienia się ani w start, ani w rozwiązaniu - tak jak serwer bazy poza kodem aplikacji.
 *
 * <p>Każdy, kto zna nazwę tabeli i kolumny, może ją czytać i zmieniać. To sprzężenie przez wspólną bazę
 * (slajd 9, „Postacie sprzężenia”), którego nie widać w importach.
 *
 * <p>Baza prowadzi dziennik dostępu, tak jak audyt w serwerze bazy danych: przy każdym odczycie i zapisie
 * ustala (po stosie wywołań), z którego modułu wariantu (start albo solution) przyszło zapytanie, i zapisuje wpis
 * {@code "<moduł> reads|writes <tabela>"}. Z tego dziennika test sprawdza Twoją macierz dostępu do tabel.
 * Wywołania spoza modułów (np. bezpośrednio z testu) nie są zapisywane.
 */
public final class Database {
    private static final String SCENE = "pl.training.exercises.m9.ex00_coupling_map.";

    private final Map<String, Map<String, Map<String, Object>>> tables = new TreeMap<>();
    private final Set<String> accessLog = new TreeSet<>();

    public void insert(String table, String id, Map<String, Object> row) {
        record("writes", table);
        rows(table).put(id, new LinkedHashMap<>(row));
    }

    /** Kopia wiersza albo {@code null}, gdy go nie ma. */
    public Map<String, Object> select(String table, String id) {
        record("reads", table);
        Map<String, Object> row = rows(table).get(id);
        return row == null ? null : new LinkedHashMap<>(row);
    }

    /** Kopie wszystkich wierszy w kolejności wstawienia. */
    public List<Map<String, Object>> selectAll(String table) {
        record("reads", table);
        var result = new ArrayList<Map<String, Object>>();
        rows(table).values().forEach(row -> result.add(new LinkedHashMap<>(row)));
        return result;
    }

    public void update(String table, String id, String column, Object value) {
        record("writes", table);
        Map<String, Object> row = rows(table).get(id);
        if (row == null) {
            throw new IllegalArgumentException("no row " + id + " in " + table);
        }
        row.put(column, value);
    }

    /** Dziennik dostępu: {@code "payments writes orders"}, posortowany, bez powtórzeń. */
    public Set<String> accessLog() {
        return Collections.unmodifiableSet(new TreeSet<>(accessLog));
    }

    private Map<String, Map<String, Object>> rows(String table) {
        return tables.computeIfAbsent(table, key -> new LinkedHashMap<>());
    }

    // pierwsza ramka stosu z klasy w module wariantu: <wariant>.<moduł>.<Klasa>
    private void record(String operation, String table) {
        Optional<String[]> caller = StackWalker.getInstance().walk(frames -> frames
                .map(StackWalker.StackFrame::getClassName)
                .filter(name -> name.startsWith(SCENE))
                .map(name -> name.substring(SCENE.length()).split("\\."))
                .filter(parts -> parts.length >= 3)
                .findFirst());
        caller.ifPresent(parts -> accessLog.add(parts[1] + " " + operation + " " + table));
    }
}
