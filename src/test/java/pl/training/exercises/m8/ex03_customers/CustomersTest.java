package pl.training.exercises.m8.ex03_customers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.exercises.m8.ex03_customers.solution.NameMigration;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, pozostałe grupy - rozwiązanie wzorcowe.
 * SolutionStep4 to kontrakt na wersji przed zwężeniem, SolutionMigration sprawdza migrację danych,
 * a SolutionRollingDeploy - starą i nową wersję aplikacji pracujące jednocześnie na tej samej tabeli.
 */
class CustomersTest {

    @Nested
    class Start extends CustomersContract {
        @Override
        protected CustomerDirectory directory(CustomerTable table) {
            return new pl.training.exercises.m8.ex03_customers.start.CustomerService(table);
        }
    }

    @Nested
    class Solution extends CustomersContract {
        @Override
        protected CustomerDirectory directory(CustomerTable table) {
            return new pl.training.exercises.m8.ex03_customers.solution.CustomerService(table);
        }
    }

    @Nested
    class SolutionStep4 extends CustomersContract {
        @Override
        protected CustomerDirectory directory(CustomerTable table) {
            return new pl.training.exercises.m8.ex03_customers.solution.step4.CustomerService(table);
        }
    }

    private static CustomerTable tableWithOldRow(String fullName) {
        CustomerTable table = new CustomerTable();
        table.insert(Map.of("id", "C1", "name", fullName, "email", "klient@poczta.pl"));
        return table;
    }

    @Nested
    class SolutionMigration {

        @ParameterizedTest(name = "\"{0}\" -> \"{1}\" + \"{2}\"")
        @CsvSource(delimiter = '|', value = {
                "Jan Kowalski           | Jan   | Kowalski",
                "Anna Nowak-Kowalska    | Anna  | Nowak-Kowalska",
                "Maria Sklodowska Curie | Maria | Sklodowska Curie",
                "Cher                   | Cher  | ''"})
        void backfillSplitsFullName(String fullName, String firstName, String lastName) {
            CustomerTable table = tableWithOldRow(fullName);

            NameMigration.backfill(table);

            Map<String, String> row = table.rows().getFirst();
            assertEquals(firstName, row.get("firstName"));
            assertEquals(lastName, row.get("lastName"));
            assertEquals(fullName, row.get("name"));
        }

        @Test
        void backfillKeepsAlreadyMigratedRowsAndCanRunTwice() {
            CustomerTable table = new CustomerTable();
            Map<String, String> corrected = new HashMap<>(Map.of("id", "C1", "name", "Jan Maria Rokita",
                    "firstName", "Jan Maria", "lastName", "Rokita", "email", "jan@poczta.pl"));
            table.insert(corrected);

            NameMigration.backfill(table);
            NameMigration.backfill(table);

            assertEquals("Jan Maria", table.rows().getFirst().get("firstName"));
            assertEquals("Rokita", table.rows().getFirst().get("lastName"));
        }

        @Test
        void contractedVersionRemovesOldColumnAtStartup() {
            CustomerTable table = tableWithOldRow("Maria Sklodowska Curie");

            new pl.training.exercises.m8.ex03_customers.solution.CustomerService(table);

            assertEquals(Map.of("id", "C1", "firstName", "Maria", "lastName", "Sklodowska Curie",
                    "email", "klient@poczta.pl"), table.rows().getFirst());
        }

        @Test
        void contractedVersionWritesOnlyNewColumns() {
            CustomerTable table = new CustomerTable();
            CustomerDirectory customers = new pl.training.exercises.m8.ex03_customers.solution.CustomerService(table);

            customers.register("Anna Nowak-Kowalska", "anna@poczta.pl");

            assertFalse(table.rows().getFirst().containsKey("name"));
        }

        @Test
        void expandedVersionWritesBothForms() {
            CustomerTable table = new CustomerTable();
            CustomerDirectory customers = new pl.training.exercises.m8.ex03_customers.solution.step4.CustomerService(table);

            customers.register("Anna Nowak-Kowalska", "anna@poczta.pl");

            assertEquals(Map.of("id", "C1", "name", "Anna Nowak-Kowalska", "firstName", "Anna",
                    "lastName", "Nowak-Kowalska", "email", "anna@poczta.pl"), table.rows().getFirst());
        }
    }

    @Nested
    class SolutionRollingDeploy {

        private final CustomerTable table = tableWithOldRow("Jan Kowalski");
        private final CustomerDirectory oldVersion = new pl.training.exercises.m8.ex03_customers.start.CustomerService(table);
        private final CustomerDirectory newVersion = new pl.training.exercises.m8.ex03_customers.solution.step4.CustomerService(table);

        @Test
        void oldVersionReadsWhatNewVersionWrote() {
            String id = newVersion.register("Maria Sklodowska Curie", "maria@nauka.pl");

            assertEquals("Sklodowska Curie, Maria <maria@nauka.pl>", oldVersion.display(id));
            assertEquals(List.of(id), oldVersion.findByLastName("Sklodowska Curie"));
        }

        @Test
        void newVersionReadsWhatOldVersionWroteAfterBackfill() {
            String id = oldVersion.register("Anna Nowak-Kowalska", "anna@poczta.pl");

            assertFalse(table.rows().getLast().containsKey("firstName"));
            assertEquals("Nowak-Kowalska, Anna <anna@poczta.pl>", newVersion.display(id));
            assertEquals("Dzien dobry, Anna!", newVersion.greeting(id));
        }

        @Test
        void bothVersionsAnswerTheSameOnSharedTable() {
            oldVersion.register("Adam Kowalski", "adam@poczta.pl");
            newVersion.register("Cher", "cher@scena.com");
            oldVersion.register("Ewa Nowak", "ewa@poczta.pl");

            assertEquals(oldVersion.alphabetical(), newVersion.alphabetical());
            assertEquals(oldVersion.findByLastName("kowalski"), newVersion.findByLastName("kowalski"));
            for (Map<String, String> row : table.rows()) {
                String id = row.get("id");
                assertEquals(oldVersion.display(id), newVersion.display(id));
                assertEquals(oldVersion.greeting(id), newVersion.greeting(id));
            }
        }

        @Test
        void afterContractionOldVersionCanNoLongerRead() {
            new pl.training.exercises.m8.ex03_customers.solution.CustomerService(table);

            assertThrows(RuntimeException.class, () -> oldVersion.display("C1"));
        }
    }
}
