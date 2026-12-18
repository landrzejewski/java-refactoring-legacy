package pl.training.exercises.m9.ex06_stock_ownership.solution.returns;

import pl.training.exercises.m9.ex06_stock_ownership.solution.inventory.Inventory;

/**
 * Zwroty: decyzja, czy towar wraca do sprzedaży, należy do zwrotów; zmiana stanu - do magazynu.
 */
public class ReturnService {
    private final Inventory inventory;

    public ReturnService(Inventory inventory) {
        this.inventory = inventory;
    }

    public void accept(String sku, int quantity, boolean damaged) {
        inventory.levelOf(sku); // nieznany produkt: wyjątek także dla towaru uszkodzonego, jak w start
        if (!damaged) {
            inventory.restock(sku, quantity);
        }
    }
}
