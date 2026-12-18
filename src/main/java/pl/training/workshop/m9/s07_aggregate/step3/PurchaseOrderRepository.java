package pl.training.workshop.m9.s07_aggregate.step3;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s07_aggregate.BeforeSave;

/**
 * Repozytorium w pamięci, które zachowuje się jak baza: zapisuje kopię, a każde wczytanie zwraca nowy obiekt.
 * Zapis nie sprawdza wersji - ostatni zapis wygrywa (lost update, slajd 9.7).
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
        rows.put(order.getId(), order.copy());
    }
}
