package pl.training.workshop.m8.s06_expand_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt migracji rozszerz/zwęź (slajdy 8.6). „Stara wersja” to kod, który czyta i zapisuje tylko kolumnę
 * {@code name} bezpośrednio w tabeli - tak działa wersja aplikacji sprzed migracji, która przy wdrożeniu
 * stopniowym pracuje równolegle z nową. Do kroku 4 musi widzieć aktualne dane.
 *
 * <pre>
 * | wariant | schemat           | zapis              | uzupełnianie | odczyt                    | flaga powitania |
 * | start   | name              | name               | -            | name                      | stała           |
 * | step1   | + first/last NULL | name               | -            | name                      | RolloutPolicy   |
 * | step2   |                   | name + nowe, 1 zap.| -            | name                      |                 |
 * | step3   |                   |                    | NameBackfill | name                      |                 |
 * | step4   |                   |                    |              | nowe za read-split-name   |                 |
 * </pre>
 */
abstract class ExpandContractContractTest {
    protected final CustomerTable table = new CustomerTable();
    protected final Flags flags = new Flags();

    /** Hook wariantu: punkt wejścia {@code CustomerModule.create(table, flags)}. */
    protected abstract Customers customers(CustomerTable table, FeatureFlags flags);

    /** Hook wariantu: czy powitanie jest za {@link RolloutPolicy} (od step1). */
    protected abstract boolean usesRolloutPolicy();

    /** Hook wariantu: czy zapis trafia też do nowych kolumn (od step2). */
    protected abstract boolean writesNewColumns();

    /** Hook wariantu: uzupełnianie starych wierszy (od step3: {@code new NameBackfill(table)}). */
    protected abstract Optional<Backfill> backfill(CustomerTable table);

    protected Customers customers() {
        return customers(table, flags);
    }

    /** Stara wersja aplikacji: czyta tylko kolumnę name. */
    protected String oldVersionReads(String id) {
        return table.row(id).get("name");
    }

    /** Stara wersja aplikacji: zapisuje tylko kolumnę name. */
    protected void oldVersionWrites(String id, String name) {
        table.update(id, Map.of("name", name));
    }

    private static RolloutPolicy greeting(int percent, Set<String> allowList, boolean killSwitch) {
        return new RolloutPolicy(FeatureFlags.FRIENDLY_GREETING, percent, allowList, killSwitch);
    }

    @Nested
    @DisplayName("zgodność ze starą wersją (każdy wariant)")
    class BackwardCompatibility {
        @Test
        @DisplayName("rejestracja: stara wersja widzi imię i nazwisko w name")
        void registrationVisibleToOldVersion() {
            customers().register("K1", "Jan", "Kowalski");
            assertEquals("Jan Kowalski", oldVersionReads("K1"));
            assertEquals("Jan Kowalski", customers().displayName("K1"));
        }

        @Test
        @DisplayName("zmiana nazwiska: stara wersja widzi aktualne dane")
        void renameVisibleToOldVersion() {
            Customers customers = customers();
            customers.register("K1", "Anna", "Nowak");
            customers.rename("K1", "Anna", "Nowak-Kowalska");
            assertEquals("Anna Nowak-Kowalska", oldVersionReads("K1"));
            assertEquals("Anna Nowak-Kowalska", customers.displayName("K1"));
        }

        @Test
        @DisplayName("wiersze zapisane przed migracją czyta się poprawnie przy odczycie ze starej i z nowych kolumn")
        void legacyRowsReadable() {
            table.insert("K0", Map.of("name", "Anna Maria Nowak"));
            Customers customers = customers();
            backfill(table).ifPresent(backfill -> {
                while (backfill.runBatch(10) > 0) {
                    // do zera pozostałych wierszy
                }
            });
            assertEquals("Anna Maria Nowak", customers.displayName("K0"));
            flags.set(new RolloutPolicy(FeatureFlags.READ_SPLIT_NAME, 100, Set.of(), false));
            assertEquals("Anna Maria Nowak", customers.displayName("K0"));
        }

        @Test
        @DisplayName("jeden zapis wiersza na operację - zapis podwójny musi być atomowy")
        void oneWritePerOperation() {
            Customers customers = customers();
            int before = table.writes();
            customers.register("K1", "Jan", "Kowalski");
            assertEquals(before + 1, table.writes());
            customers.rename("K1", "Jan", "Nowak");
            assertEquals(before + 2, table.writes());
        }

        @Test
        @DisplayName("zapis podwójny wypełnia nowe kolumny (od step2), wcześniej zostają puste")
        void dualWriteFillsNewColumns() {
            customers().register("K1", "Jan", "Kowalski");
            Map<String, String> row = table.row("K1");
            if (writesNewColumns()) {
                assertEquals("Jan", row.get("first_name"));
                assertEquals("Kowalski", row.get("last_name"));
            } else {
                assertNull(row.get("first_name"));
                assertNull(row.get("last_name"));
            }
        }
    }

    @Nested
    @DisplayName("flaga powitania po imieniu")
    class Greeting {
        @Test
        @DisplayName("wyłącznik awaryjny wygrywa z listą użytkowników")
        void killSwitchWinsOverAllowList() {
            flags.set(greeting(100, Set.of("K1"), true));
            Customers customers = customers();
            customers.register("K1", "Jan", "Kowalski");
            assertEquals("Dzień dobry, Jan Kowalski", customers.greeting("K1"));
        }

        @Test
        @DisplayName("użytkownik z listy dostaje nową funkcję - o ile flaga nie jest stałą w kodzie")
        void allowListEnablesFeature() {
            flags.set(greeting(0, Set.of("K1"), false));
            Customers customers = customers();
            customers.register("K1", "Jan", "Kowalski");
            customers.register("K2", "Ewa", "Lis");
            assertEquals(usesRolloutPolicy() ? "Cześć, Jan!" : "Dzień dobry, Jan Kowalski", customers.greeting("K1"));
            assertEquals("Dzień dobry, Ewa Lis", customers.greeting("K2"));
        }
    }

    @Nested
    @DisplayName("uzupełnianie starych wierszy (od step3)")
    class Backfilling {
        private Backfill backfillWithLegacyRows() {
            List.of("Anna Maria Nowak", "Jan Kowalski", "Ewa Lis", "Piotr Wiśniewski", "Ola Kot").forEach(name ->
                    table.insert("K" + table.ids().size(), Map.of("name", name)));
            customers();
            Optional<Backfill> backfill = backfill(table);
            assumeTrue(backfill.isPresent(), "uzupełnianie pojawia się w step3");
            return backfill.get();
        }

        @Test
        @DisplayName("postęp mierzony liczbą pozostałych wierszy dochodzi do zera")
        void remainingReachesZero() {
            Backfill backfill = backfillWithLegacyRows();
            assertEquals(5, backfill.remaining());
            assertEquals(2, backfill.runBatch(2));
            assertEquals(3, backfill.remaining());
            backfill.runBatch(2);
            backfill.runBatch(2);
            assertEquals(0, backfill.remaining());
            assertEquals(Map.of("name", "Anna Maria Nowak", "first_name", "Anna Maria", "last_name", "Nowak"),
                    withoutId(table.row("K0")));
        }

        @Test
        @DisplayName("idempotentność: drugie uruchomienie niczego nie zmienia")
        void idempotent() {
            Backfill backfill = backfillWithLegacyRows();
            backfill.runBatch(100);
            Map<String, Map<String, String>> afterFirst = table.snapshot();
            int writes = table.writes();
            assertEquals(0, backfill.runBatch(100));
            assertEquals(afterFirst, table.snapshot());
            assertEquals(writes, table.writes());
        }

        @Test
        @DisplayName("zapis starej instancji (tylko name) po uzupełnieniu jest wykryty jako nieaktualny wiersz")
        void staleWriteFromOldInstanceDetected() {
            Backfill backfill = backfillWithLegacyRows();
            backfill.runBatch(100);
            oldVersionWrites("K1", "Jan Nowak");
            assertEquals(1, backfill.remaining(), "przełączenie odczytu teraz pokazałoby stare nazwisko");
            backfill.runBatch(100);
            assertEquals("Nowak", table.row("K1").get("last_name"));
            assertEquals(0, backfill.remaining());
        }
    }

    private static Map<String, String> withoutId(Map<String, String> row) {
        Map<String, String> copy = new java.util.HashMap<>(row);
        copy.remove("id");
        return copy;
    }
}
