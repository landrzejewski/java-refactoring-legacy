package pl.training.workshop.m8.s06_expand_contract.step4;

import java.util.Map;

import pl.training.workshop.m8.s06_expand_contract.CustomerTable;
import pl.training.workshop.m8.s06_expand_contract.FeatureFlags;

/**
 * Krok 4: odczyt z nowych kolumn za polityką {@code read-split-name}, włączaną dopiero, gdy uzupełnianie
 * pokazuje 0 pozostałych wierszy. Zapis podwójny zostaje - stara wersja i powrót do niej czytają {@code name}.
 * Kroki 5-6 (koniec zapisu do {@code name}, usunięcie kolumny) to osobne, późniejsze wdrożenia.
 */
class CustomerStore {
    private final CustomerTable table;
    private final FeatureFlags flags;

    CustomerStore(CustomerTable table, FeatureFlags flags) {
        this.table = table;
        this.flags = flags;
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
        Map<String, String> row = table.row(id);
        if (readsSplitName(id)) {
            return row.get("first_name") + " " + row.get("last_name");
        }
        return row.get("name");
    }

    String firstName(String id) {
        if (readsSplitName(id)) {
            return table.row(id).get("first_name");
        }
        return fullName(id).split(" ")[0];
    }

    private boolean readsSplitName(String id) {
        return flags.policy(FeatureFlags.READ_SPLIT_NAME).enabledFor(id);
    }
}
