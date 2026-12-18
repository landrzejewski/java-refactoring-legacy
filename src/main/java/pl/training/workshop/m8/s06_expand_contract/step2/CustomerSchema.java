package pl.training.workshop.m8.s06_expand_contract.step2;

import pl.training.workshop.m8.s06_expand_contract.CustomerTable;

/**
 * Krok 1 rozszerz/zwęź: tylko schemat. Nowe kolumny dopuszczają NULL, więc stara wersja aplikacji, która
 * zapisuje samo {@code name}, nadal działa. Migracja jest idempotentna.
 */
final class CustomerSchema {
    private CustomerSchema() {
    }

    static void expand(CustomerTable table) {
        table.addNullableColumn("first_name");
        table.addNullableColumn("last_name");
    }
}
