package pl.training.workshop.m9.s07_aggregate.step4;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s07_aggregate.BeforeSave;
import pl.training.workshop.m9.s07_aggregate.ConcurrentModification;

/**
 * Repozytorium w pamięci, które zachowuje się jak baza: zapisuje kopię, a każde wczytanie zwraca nowy obiekt.
 * Zapis odpowiada {@code UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?}: inna wersja w bazie
 * (zero zmienionych wierszy) oznacza konflikt, a nie nadpisanie cudzej zmiany.
 */
class PurchaseOrderRepository {
    private final Map<String, PurchaseOrder> rows = new HashMap<>();
    private final BeforeSave beforeSave;

    PurchaseOrderRepository(BeforeSave beforeSave) {
        this.beforeSave = beforeSave;
    }

    PurchaseOrder load(String id) {
        PurchaseOrder row = rows.get(id);
        if (row == null) {
            throw new IllegalArgumentException("unknown order " + id);
        }
        return row.copy();
    }

    void save(PurchaseOrder order) {
        beforeSave.beforeSave(order.getId());
        PurchaseOrder stored = rows.get(order.getId());
        if (stored != null && stored.version() != order.version()) {
            throw new ConcurrentModification(order.getId());
        }
        rows.put(order.getId(), order.nextVersion());
    }
}
