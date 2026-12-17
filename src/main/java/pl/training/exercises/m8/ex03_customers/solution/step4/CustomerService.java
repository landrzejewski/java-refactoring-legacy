package pl.training.exercises.m8.ex03_customers.solution.step4;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m8.ex03_customers.CustomerDirectory;
import pl.training.exercises.m8.ex03_customers.CustomerTable;
import pl.training.exercises.m8.ex03_customers.solution.Columns;
import pl.training.exercises.m8.ex03_customers.solution.NameMigration;
import pl.training.exercises.m8.ex03_customers.solution.PersonName;

/**
 * Stan po kroku 4 (rozszerzenie, przełączenie odczytu i uzupełnienie danych), przed zwężeniem.
 * Zapis do obu postaci, odczyt z nowych kolumn z powrotem do {@code name}. Tę wersję można jeszcze wycofać:
 * poprzednia wersja aplikacji czyta {@code name}, które wciąż jest zapisywane.
 */
public class CustomerService implements CustomerDirectory {

    private final CustomerTable table;

    public CustomerService(CustomerTable table) {
        this.table = table;
        NameMigration.backfill(table);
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
        row.put(Columns.NAME, PersonName.normalize(fullName));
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
        return "Dzien dobry, " + nameOf(row(id)).firstName() + "!";
    }

    @Override
    public List<String> findByLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return List.of();
        }
        return table.rows().stream()
                .filter(row -> nameOf(row).hasLastName(lastName))
                .map(row -> row.get(Columns.ID))
                .toList();
    }

    @Override
    public List<String> alphabetical() {
        return table.rows().stream()
                .sorted(Comparator.comparing(CustomerService::nameOf, PersonName.ALPHABETICAL))
                .map(CustomerService::display)
                .toList();
    }

    /**
     * Krok 3: nowe kolumny, a gdy ich brak - stara. Uzupełnienie przy starcie nie wystarcza: podczas wdrożenia
     * poprzednia wersja aplikacji, działająca obok, wciąż dopisuje wiersze z samym {@code name}.
     */
    private static PersonName nameOf(Map<String, String> row) {
        return row.containsKey(Columns.FIRST_NAME)
                ? PersonName.fromColumns(row)
                : PersonName.parse(row.get(Columns.NAME));
    }

    private Map<String, String> row(String id) {
        return table.findById(id).orElseThrow(() -> new IllegalArgumentException("Nie ma klienta: " + id));
    }

    private static String display(Map<String, String> row) {
        return nameOf(row).formal() + " <" + row.get(Columns.EMAIL) + ">";
    }
}
