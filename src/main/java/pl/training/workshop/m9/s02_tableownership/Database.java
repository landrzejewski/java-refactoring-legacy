package pl.training.workshop.m9.s02_tableownership;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jedna wspólna baza aplikacji, wspólna dla wszystkich wariantów sceny. Każdy, kto ma do niej referencję, może
 * czytać i zmieniać każdą tabelę: dokładnie tak działa wspólny schemat w prawdziwym monolicie.
 *
 * <p>Tabele i kolumny są tu napisami ({@code table("bookings")}, {@code text("status")}), więc kompilator nie
 * wie, kto zna którą tabelę. Tę wiedzę wydobywa z tekstu źródeł {@code ModuleMap} i pokazuje S02TableOwnershipTest.
 */
public final class Database {
    /** Wiersz tabeli: nazwa kolumny i wartość. */
    public static final class Row {
        private final Map<String, Object> columns = new LinkedHashMap<>();

        public Row set(String column, Object value) {
            columns.put(column, value);
            return this;
        }

        public String text(String column) {
            return (String) columns.get(column);
        }

        public int number(String column) {
            return (Integer) columns.getOrDefault(column, 0);
        }
    }

    /** Tabela z kluczem głównym; wiersze w kolejności wstawiania. */
    public static final class Table {
        private final Map<String, Row> rows = new LinkedHashMap<>();

        public Row find(String key) {
            return rows.get(key);
        }

        public Row findOrCreate(String key) {
            return rows.computeIfAbsent(key, missing -> new Row());
        }

        public List<Row> all() {
            return new ArrayList<>(rows.values());
        }

        public int size() {
            return rows.size();
        }
    }

    private final Map<String, Table> tables = new LinkedHashMap<>();

    public Table table(String name) {
        return tables.computeIfAbsent(name, missing -> new Table());
    }
}
