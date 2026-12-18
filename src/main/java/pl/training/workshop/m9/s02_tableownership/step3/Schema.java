package pl.training.workshop.m9.s02_tableownership.step3;

import java.util.Set;

import pl.training.workshop.m9.s02_tableownership.Database;

/**
 * Krok 3: część wspólnej bazy przydzielona jednemu modułowi. W prawdziwej bazie to osobny schemat i użytkownik
 * z uprawnieniami tylko do swoich tabel. Tabele dostają przedrostek modułu ({@code sales.bookings}), więc dwa
 * moduły nie mogą przypadkiem użyć tej samej.
 *
 * <p>Jedna transakcja nadal może objąć kilka schematów, więc nie płacimy ceny systemu rozproszonego.
 */
public final class Schema {
    private final Database database;
    private final String module;
    private final Set<String> tables;

    public Schema(Database database, String module, String... tables) {
        this.database = database;
        this.module = module;
        this.tables = Set.of(tables);
    }

    public Database.Table table(String name) {
        if (!tables.contains(name)) {
            throw new IllegalStateException("module " + module + " does not own table " + name);
        }
        return database.table(module + "." + name);
    }
}
