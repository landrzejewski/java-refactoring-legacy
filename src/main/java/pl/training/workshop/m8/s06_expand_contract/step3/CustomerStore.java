package pl.training.workshop.m8.s06_expand_contract.step3;

import java.util.Map;

import pl.training.workshop.m8.s06_expand_contract.CustomerTable;

/**
 * Krok 2: zapis podwójny. Każdy zapis trafia do {@code name} i do nowych kolumn w JEDNYM poleceniu, więc
 * formaty nie mogą się rozjechać. Odczyt nadal z {@code name}.
 */
class CustomerStore {
    private final CustomerTable table;

    CustomerStore(CustomerTable table) {
        this.table = table;
    }

    void register(String id, String firstName, String lastName) {
        table.insert(id, columns(firstName, lastName));
    }

    void rename(String id, String firstName, String lastName) {
        table.update(id, columns(firstName, lastName));
    }

    private static Map<String, String> columns(String firstName, String lastName) {
        return Map.of("name", firstName + " " + lastName, "first_name", firstName, "last_name", lastName);
    }

    String fullName(String id) {
        return table.row(id).get("name");
    }

    /** Imię zgadywane z kolumny {@code name} - pierwsze słowo. */
    String firstName(String id) {
        return fullName(id).split(" ")[0];
    }
}
