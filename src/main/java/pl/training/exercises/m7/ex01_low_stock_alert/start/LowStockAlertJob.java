package pl.training.exercises.m7.ex01_low_stock_alert.start;

import java.time.Instant;

import pl.training.exercises.m7.ex01_low_stock_alert.SmsGateway;
import pl.training.exercises.m7.ex01_low_stock_alert.StockLevel;
import pl.training.exercises.m7.ex01_low_stock_alert.WarehouseDb;

/**
 * Zadanie uruchamiane co godzinę: SMS do kierownika magazynu dla każdego produktu poniżej progu.
 * Trzy ukryte zależności: {@code new WarehouseDb()}, {@code Instant.now()} i singleton {@code SmsGateway}.
 * Tu pracujesz. Konstruktor bez parametrów musi zostać - woła go harmonogram zadań.
 */
public class LowStockAlertJob implements Runnable {
    static final String WAREHOUSE_MANAGER_PHONE = "+48600100200";

    @Override
    public void run() {
        WarehouseDb db = new WarehouseDb();
        String stamp = Instant.now().toString();
        for (StockLevel level : db.levels()) {
            if (level.available() < level.threshold()) {
                SmsGateway.getInstance().send(WAREHOUSE_MANAGER_PHONE, "Niski stan " + level.sku() + ": zostało "
                        + level.available() + " szt. (próg " + level.threshold() + "), " + stamp);
            }
        }
    }
}
