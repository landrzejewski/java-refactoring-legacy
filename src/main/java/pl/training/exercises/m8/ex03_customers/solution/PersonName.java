package pl.training.exercises.m8.ex03_customers.solution;

import java.util.Comparator;
import java.util.Map;

/**
 * Imię i nazwisko klienta. Reguła podziału pełnego imienia i nazwiska jest tylko tutaj (krok 1):
 * imię to pierwsze słowo, nazwisko to cała reszta (może mieć kilka słów); jedno słowo to samo imię.
 */
public record PersonName(String firstName, String lastName) {

    public static final Comparator<PersonName> ALPHABETICAL = Comparator
            .comparing((PersonName name) -> name.lastName().toLowerCase())
            .thenComparing(name -> name.firstName().toLowerCase());

    public static PersonName parse(String fullName) {
        String normalized = normalize(fullName);
        int space = normalized.indexOf(' ');
        if (space < 0) {
            return new PersonName(normalized, "");
        }
        return new PersonName(normalized.substring(0, space), normalized.substring(space + 1));
    }

    public static String normalize(String fullName) {
        return fullName.trim().replaceAll("\\s+", " ");
    }

    public static PersonName fromColumns(Map<String, String> row) {
        return new PersonName(row.get(Columns.FIRST_NAME), row.get(Columns.LAST_NAME));
    }

    public boolean hasLastName(String candidate) {
        return lastName.equalsIgnoreCase(candidate.trim());
    }

    /** "Nazwisko, Imie" albo samo imię, gdy nazwiska brak. */
    public String formal() {
        return lastName.isEmpty() ? firstName : lastName + ", " + firstName;
    }
}
