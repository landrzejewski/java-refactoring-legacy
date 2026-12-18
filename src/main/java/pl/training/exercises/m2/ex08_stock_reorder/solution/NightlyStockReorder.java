package pl.training.exercises.m2.ex08_stock_reorder.solution;

import java.time.Clock;
import java.time.Instant;
import java.util.function.Supplier;

import pl.training.exercises.m2.ex08_stock_reorder.ReorderJob;
import pl.training.exercises.m2.ex08_stock_reorder.StockLevel;

/**
 * Rozwiązanie po trzech ruchach: Extract and Override Call (przejściowo), Parameterize Constructor
 * z Extract Interface ({@link StockSource}, {@link Clock}) i Introduce Instance Delegator ({@link EdiSender}).
 * Konstruktor bezargumentowy zostaje; baza powstaje przy każdym {@code run()} (fabryka), a czas jest
 * odczytywany raz na przebieg - wszystkie komunikaty jednej nocy mają ten sam znacznik.
 */
public class NightlyStockReorder implements ReorderJob {
    private final Supplier<StockSource> db;
    private final Clock clock;
    private final EdiSender edi;

    /** Konstruktor używany przez harmonogram zadań (refleksja) - nie zmieniaj sygnatury. */
    public NightlyStockReorder() {
        this(WarehouseDb::new, Clock.systemUTC(), SupplierEdi::send);
    }

    /** Szwy: fabryka bazy, zegar i wysyłka EDI podane z zewnątrz. */
    public NightlyStockReorder(Supplier<StockSource> db, Clock clock, EdiSender edi) {
        this.db = db;
        this.clock = clock;
        this.edi = edi;
    }

    @Override
    public void run() {
        StockSource stock = db.get();
        Instant now = Instant.now(clock);
        for (StockLevel level : stock.levels()) {
            if (level.available() < level.minimum()) {
                edi.send("ORDERS", "REORDER;" + level.sku() + ";" + level.reorderQuantity() + ";" + now);
            }
        }
    }
}
