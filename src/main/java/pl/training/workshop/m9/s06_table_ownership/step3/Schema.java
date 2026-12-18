package pl.training.workshop.m9.s06_table_ownership.step3;

import java.util.Map;
import java.util.Set;

/** Uchwyt bazy z uprawnieniami jednego modułu - odpowiednik osobnego użytkownika bazy danych. */
public final class Schema {
    private final String module;
    private final Set<String> ownedTables;
    private final Map<String, Map<String, Map<String, Object>>> tables;

    Schema(String module, Set<String> ownedTables, Map<String, Map<String, Map<String, Object>>> tables) {
        this.module = module;
        this.ownedTables = ownedTables;
        this.tables = tables;
    }

    public Map<String, Map<String, Object>> table(String name) {
        if (!ownedTables.contains(name)) {
            throw new AccessDenied(module + " has no access to table " + name);
        }
        return tables.get(name);
    }
}
