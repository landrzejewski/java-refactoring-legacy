package pl.training.workshop.m8.s06_expand_contract.start;

import java.util.Map;

import pl.training.workshop.m8.s06_expand_contract.CustomerTable;

/** Dostęp do tabeli: imię i nazwisko w jednej kolumnie {@code name}. */
class CustomerStore {
    private final CustomerTable table;

    CustomerStore(CustomerTable table) {
        this.table = table;
    }

    void register(String id, String firstName, String lastName) {
        table.insert(id, Map.of("name", firstName + " " + lastName));
    }

    void rename(String id, String firstName, String lastName) {
        table.update(id, Map.of("name", firstName + " " + lastName));
    }

    String fullName(String id) {
        return table.row(id).get("name");
    }

    /** Imię zgadywane z kolumny {@code name} - pierwsze słowo. */
    String firstName(String id) {
        return fullName(id).split(" ")[0];
    }
}
