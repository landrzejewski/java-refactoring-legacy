package pl.training.exercises.m8.ex03_customers.solution;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m8.ex03_customers.CustomerDirectory;
import pl.training.exercises.m8.ex03_customers.CustomerTable;

/**
 * Stan po kroku 5 (zwężenie): usługa zapisuje i czyta tylko {@code firstName}/{@code lastName}.
 * Przy starcie dokańcza migrację: uzupełnia wiersze zapisane jeszcze przez starsze wersje i usuwa kolumnę {@code name}.
 */
public class CustomerService implements CustomerDirectory {

    private final CustomerTable table;

    public CustomerService(CustomerTable table) {
        this.table = table;
        NameMigration.backfill(table);
        NameMigration.dropNameColumn(table);
    }

    @Override
    public String register(String fullName, String email) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Imie i nazwisko sa wymagane");
        }
        PersonName name = PersonName.parse(fullName);
        Map<String, String> row = new LinkedHashMap<>();
        String id = table.nextId();
        row.put(Columns.ID, id);
        row.put(Columns.FIRST_NAME, name.firstName());
        row.put(Columns.LAST_NAME, name.lastName());
        row.put(Columns.EMAIL, email.trim().toLowerCase());
        table.insert(row);
        return id;
    }

    @Override
    public String display(String id) {
        return display(row(id));
    }

    @Override
    public String greeting(String id) {
        return "Dzien dobry, " + PersonName.fromColumns(row(id)).firstName() + "!";
    }

    @Override
    public List<String> findByLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return List.of();
        }
        return table.rows().stream()
                .filter(row -> PersonName.fromColumns(row).hasLastName(lastName))
                .map(row -> row.get(Columns.ID))
                .toList();
    }

    @Override
    public List<String> alphabetical() {
        return table.rows().stream()
                .sorted(Comparator.comparing(PersonName::fromColumns, PersonName.ALPHABETICAL))
                .map(CustomerService::display)
                .toList();
    }

    private Map<String, String> row(String id) {
        return table.findById(id).orElseThrow(() -> new IllegalArgumentException("Nie ma klienta: " + id));
    }

    private static String display(Map<String, String> row) {
        return PersonName.fromColumns(row).formal() + " <" + row.get(Columns.EMAIL) + ">";
    }
}
