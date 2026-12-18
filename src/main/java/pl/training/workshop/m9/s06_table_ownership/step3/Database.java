package pl.training.workshop.m9.s06_table_ownership.step3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Krok 3: jedna baza, ale schemat i „użytkownik” na moduł (slajd 9.6). Moduł dostaje przez
 * {@link #schemaFor} uchwyt tylko do swoich tabel. Dostęp do cudzej tabeli kończy się {@link AccessDenied}
 * przy pierwszym zapytaniu, a nie dopiero przy przeglądzie kodu.
 */
public class Database {
    private static final Map<String, Set<String>> OWNED_TABLES = Map.of(
            "orders", Set.of("orders"),
            "loyalty", Set.of("loyalty_points"),
            "reports", Set.of());

    private final Map<String, Map<String, Map<String, Object>>> tables = new LinkedHashMap<>();

    public Database() {
        tables.put("orders", new LinkedHashMap<>());
        tables.put("loyalty_points", new LinkedHashMap<>());
    }

    public Schema schemaFor(String module) {
        return new Schema(module, OWNED_TABLES.getOrDefault(module, Set.of()), tables);
    }
}
