package pl.training.exercises.m8.ex03_customers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie katalogu klientów widziane z zewnątrz. Tabela startuje z wierszami w starym formacie (tylko {@code name}),
 * jak w produkcji w dniu migracji, a testy dopisują nowe wiersze przez usługę. Odczyt, wyszukiwanie i wyświetlanie
 * mają działać tak samo dla obu rodzajów danych - przed migracją, w trakcie i po niej.
 * Te same testy uruchamia {@link CustomersTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link CustomerDirectory} i {@link CustomerTable}.
 */
abstract class CustomersContract {

    private CustomerDirectory customers;

    /** Uruchamia usługę na tabeli, w której są już dane (jak start nowej wersji aplikacji na produkcyjnej bazie). */
    protected abstract CustomerDirectory directory(CustomerTable table);

    @BeforeEach
    void startOnExistingData() {
        CustomerTable table = new CustomerTable();
        table.insert(Map.of("id", "C1", "name", "Jan Kowalski", "email", "jan.kowalski@poczta.pl"));
        table.insert(Map.of("id", "C2", "name", "Anna Nowak", "email", "anna.nowak@poczta.pl"));
        table.insert(Map.of("id", "C3", "name", "Maria Sklodowska Curie", "email", "maria@nauka.pl"));
        table.insert(Map.of("id", "C4", "name", "Cher", "email", "cher@scena.com"));
        customers = directory(table);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "C1 | Kowalski, Jan <jan.kowalski@poczta.pl>",
            "C3 | Sklodowska Curie, Maria <maria@nauka.pl>",
            "C4 | Cher <cher@scena.com>"})
    void displaysExistingCustomers(String id, String expected) {
        assertEquals(expected, customers.display(id));
    }

    @Test
    void registeredCustomerGetsNextIdAndNormalizedData() {
        String id = customers.register("  Ewa   Nowak-Kowalska ", " Ewa.NK@Poczta.pl ");

        assertEquals("C5", id);
        assertEquals("Nowak-Kowalska, Ewa <ewa.nk@poczta.pl>", customers.display(id));
    }

    @Test
    void registeredAndExistingCustomerLookTheSame() {
        String id = customers.register("Jan Kowalski", "jan.kowalski@poczta.pl");

        assertEquals(customers.display("C1"), customers.display(id));
        assertEquals(customers.greeting("C1"), customers.greeting(id));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "Jan Kowalski           | Dzien dobry, Jan!",
            "Maria Sklodowska Curie | Dzien dobry, Maria!",
            "Prince                 | Dzien dobry, Prince!"})
    void greetsByFirstName(String fullName, String expected) {
        assertEquals(expected, customers.greeting(customers.register(fullName, "klient@poczta.pl")));
    }

    @Test
    void greetsExistingCustomersByFirstName() {
        assertEquals("Dzien dobry, Maria!", customers.greeting("C3"));
        assertEquals("Dzien dobry, Cher!", customers.greeting("C4"));
    }

    @Test
    void findsExistingAndNewCustomersByLastNameInOrderOfRegistration() {
        String adam = customers.register("Adam Kowalski", "adam@poczta.pl");

        assertEquals(List.of("C1", adam), customers.findByLastName("Kowalski"));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"kowalski", "KOWALSKI", "  Kowalski "})
    void lastNameSearchIgnoresCaseAndSpaces(String query) {
        assertEquals(List.of("C1"), customers.findByLastName(query));
    }

    @Test
    void lastNameSearchMatchesWholeLastName() {
        String other = customers.register("Piotr Curie", "piotr@nauka.pl");

        assertEquals(List.of(other), customers.findByLastName("Curie"));
        assertEquals(List.of("C3"), customers.findByLastName("sklodowska curie"));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "   ", "Cher"})
    void searchDoesNotMatchMissingLastName(String query) {
        assertEquals(List.of(), customers.findByLastName(query));
    }

    @Test
    void alphabeticalOrderMixesExistingAndNewCustomers() {
        customers.register("Adam Kowalski", "adam@poczta.pl");
        customers.register("ewa nowak", "ewa@poczta.pl");

        assertEquals(List.of(
                "Cher <cher@scena.com>",
                "Kowalski, Adam <adam@poczta.pl>",
                "Kowalski, Jan <jan.kowalski@poczta.pl>",
                "Nowak, Anna <anna.nowak@poczta.pl>",
                "nowak, ewa <ewa@poczta.pl>",
                "Sklodowska Curie, Maria <maria@nauka.pl>"), customers.alphabetical());
    }

    @Test
    void unknownCustomerIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> customers.display("C99"));
        assertEquals("Nie ma klienta: C99", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> customers.greeting("C99"));
    }

    @Test
    void blankNameIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> customers.register("  ", "nikt@poczta.pl"));
        assertEquals("Imie i nazwisko sa wymagane", error.getMessage());
    }
}
