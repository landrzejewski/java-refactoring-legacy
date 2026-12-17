package pl.training.exercises.m8.ex03_customers.solution;

import java.util.Map;

import pl.training.exercises.m8.ex03_customers.CustomerTable;

/**
 * Migracje danych uruchamiane przy starcie aplikacji (jak skrypty Flyway albo Liquibase).
 * Każda jest idempotentna: drugie uruchomienie niczego nie zmienia.
 */
public final class NameMigration {

    private NameMigration() {
    }

    /** Krok 4: uzupełnia nowe kolumny w wierszach, które mają tylko {@code name}. Wypełnionych nie rusza. */
    public static void backfill(CustomerTable table) {
        for (Map<String, String> row : table.rows()) {
            if (row.containsKey(Columns.FIRST_NAME) || !row.containsKey(Columns.NAME)) {
                continue;
            }
            PersonName name = PersonName.parse(row.get(Columns.NAME));
            row.put(Columns.FIRST_NAME, name.firstName());
            row.put(Columns.LAST_NAME, name.lastName());
        }
    }

    /** Krok 5: usuwa starą kolumnę. Po tej migracji poprzednia wersja aplikacji nie odczyta już danych. */
    public static void dropNameColumn(CustomerTable table) {
        for (Map<String, String> row : table.rows()) {
            row.remove(Columns.NAME);
        }
    }
}
