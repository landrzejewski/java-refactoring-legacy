package pl.training.workshop.m3.s03_cohesion_coupling.step4;

import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/**
 * Krok 3: moduł głęboki (Ousterhout) - prosty interfejs {@code choose(order)} ukrywa decyzję, która się
 * zmieni (Parnas): algorytm wyboru magazynu i magazyn awaryjny. Klienci nie znają regionów ani kodu CEN.
 * Krok 4: czyta {@link Inventory} wprost - płytki pośrednik zniknął.
 */
class WarehouseSelector {
    private static final String CENTRAL = "CEN";

    private final Inventory inventory;

    WarehouseSelector(Inventory inventory) {
        this.inventory = inventory;
    }

    /** Pierwszy magazyn w regionie klienta z całą ilością; jeśli żaden - magazyn centralny. */
    String choose(Order order) {
        for (Warehouse warehouse : inventory.all()) {
            if (warehouse.getRegion().equals(order.region()) && hasEnough(warehouse, order)) {
                return warehouse.getCode();
            }
        }
        return CENTRAL;
    }

    /** Magazyn dla kanałów bez wyboru (marketplace). */
    String central() {
        return CENTRAL;
    }

    private boolean hasEnough(Warehouse warehouse, Order order) {
        return warehouse.item(order.sku()).getAvailable() >= order.quantity();
    }
}
