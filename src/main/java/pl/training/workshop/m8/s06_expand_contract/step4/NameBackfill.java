package pl.training.workshop.m8.s06_expand_contract.step4;

import java.util.Map;

import pl.training.workshop.m8.s06_expand_contract.Backfill;
import pl.training.workshop.m8.s06_expand_contract.CustomerTable;

/**
 * Krok 3: uzupełnienie starych wierszy. Uruchamiane dopiero, gdy WSZYSTKIE instancje zapisują podwójnie.
 * Idempotentne: wiersz zgodny z {@code name} jest pomijany, a ponowne przetworzenie daje ten sam wynik.
 * Wiersz wymaga pracy, gdy nowe kolumny są puste albo nie zgadzają się z {@code name} (zapis starej instancji).
 */
public final class NameBackfill implements Backfill {
    private final CustomerTable table;

    /** Punkt wejścia używany przez testy (od step3) – nie zmieniaj sygnatury. */
    public NameBackfill(CustomerTable table) {
        this.table = table;
    }

    @Override
    public int runBatch(int size) {
        int processed = 0;
        for (String id : table.ids()) {
            if (processed == size) {
                break;
            }
            Map<String, String> row = table.row(id);
            if (needsWork(row)) {
                String name = row.get("name");
                int lastSpace = name.lastIndexOf(' ');
                table.update(id, Map.of("first_name", name.substring(0, lastSpace), "last_name", name.substring(lastSpace + 1)));
                processed++;
            }
        }
        return processed;
    }

    @Override
    public int remaining() {
        return (int) table.ids().stream().map(table::row).filter(NameBackfill::needsWork).count();
    }

    private static boolean needsWork(Map<String, String> row) {
        String first = row.get("first_name");
        String last = row.get("last_name");
        return first == null || last == null || !(first + " " + last).equals(row.get("name"));
    }
}
