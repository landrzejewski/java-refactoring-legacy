package pl.training.workshop.m3.s03_cohesion_coupling.step3;

import java.util.ArrayList;
import java.util.List;

/**
 * Moduł płytki (Ousterhout): interfejs tak złożony jak implementacja. Przekazuje wywołania do
 * {@link Inventory} bez własnej logiki i nie ukrywa żadnej decyzji - dodaje tylko miejsce do czytania.
 */
class StockServiceDelegate {
    private final Inventory inventory;

    StockServiceDelegate(Inventory inventory) {
        this.inventory = inventory;
    }

    List<Warehouse> getWarehouses() {
        return new ArrayList<>(inventory.all());
    }

    StockItem getItem(String warehouse, String sku) {
        return inventory.warehouse(warehouse).item(sku);
    }
}
