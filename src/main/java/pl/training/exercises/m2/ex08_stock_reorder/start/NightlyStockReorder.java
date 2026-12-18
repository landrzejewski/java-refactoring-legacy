package pl.training.exercises.m2.ex08_stock_reorder.start;

import java.time.Instant;

import pl.training.exercises.m2.ex08_stock_reorder.ReorderJob;
import pl.training.exercises.m2.ex08_stock_reorder.StockLevel;

/**
 * Start: nocne uzupełnianie stanów. Dla każdego towaru poniżej minimum wysyła do dostawcy komunikat EDI
 * {@code REORDER;sku;ilość;znacznik czasu}. Baza przez {@code new}, czas przez {@code Instant.now()},
 * wysyłka statyczna - żadnego szwu.
 */
public class NightlyStockReorder implements ReorderJob {

    /** Konstruktor używany przez harmonogram zadań (refleksja) - nie zmieniaj sygnatury. */
    public NightlyStockReorder() {
    }

    @Override
    public void run() {
        WarehouseDb db = new WarehouseDb();
        Instant now = Instant.now();
        for (StockLevel level : db.levels()) {
            if (level.available() < level.minimum()) {
                SupplierEdi.send("ORDERS", "REORDER;" + level.sku() + ";" + level.reorderQuantity() + ";" + now);
            }
        }
    }
}
