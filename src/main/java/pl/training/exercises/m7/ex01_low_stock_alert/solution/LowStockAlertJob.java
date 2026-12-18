package pl.training.exercises.m7.ex01_low_stock_alert.solution;

import java.time.Clock;
import java.time.Instant;
import java.util.function.Supplier;

import pl.training.exercises.m7.ex01_low_stock_alert.SmsGateway;
import pl.training.exercises.m7.ex01_low_stock_alert.StockLevel;
import pl.training.exercises.m7.ex01_low_stock_alert.WarehouseDb;

/**
 * Rozwiązanie: delegat instancyjny dla singletonu i parametryzacja konstruktora.
 *
 * <p>Konstruktor bez parametrów niczego nie otwiera: baza powstaje przy każdym {@code run()}, a singleton
 * jest pobierany dopiero przy wysyłce - tak jak w start. Dlatego delegat to lambda, a nie
 * {@code SmsGateway.getInstance()::send}: referencja do metody wylicza odbiorcę od razu, czyli przy
 * tworzeniu zadania, i przenosi połączenie z operatorem do konstruktora.
 */
public class LowStockAlertJob implements Runnable {
    static final String WAREHOUSE_MANAGER_PHONE = "+48600100200";

    private final Supplier<WarehouseDb> warehouse;
    private final Clock clock;
    private final SmsSender sms;

    /** Punkt wejścia harmonogramu zadań - zachowanie produkcyjne bez zmian. */
    public LowStockAlertJob() {
        this(WarehouseDb::new, Clock.systemUTC(), (phone, text) -> SmsGateway.getInstance().send(phone, text));
    }

    public LowStockAlertJob(Supplier<WarehouseDb> warehouse, Clock clock, SmsSender sms) {
        this.warehouse = warehouse;
        this.clock = clock;
        this.sms = sms;
    }

    @Override
    public void run() {
        WarehouseDb db = warehouse.get();
        String stamp = Instant.now(clock).toString();
        for (StockLevel level : db.levels()) {
            if (level.available() < level.threshold()) {
                sms.send(WAREHOUSE_MANAGER_PHONE, "Niski stan " + level.sku() + ": zostało "
                        + level.available() + " szt. (próg " + level.threshold() + "), " + stamp);
            }
        }
    }
}
