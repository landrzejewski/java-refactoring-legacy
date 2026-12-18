package pl.training.exercises.m6.ex08_stock_observer.start;

import pl.training.exercises.m6.ex08_stock_observer.Mailer;
import pl.training.exercises.m6.ex08_stock_observer.PurchasingClient;
import pl.training.exercises.m6.ex08_stock_observer.StockOperations;
import pl.training.exercises.m6.ex08_stock_observer.StockRepository;
import pl.training.exercises.m6.ex08_stock_observer.StorefrontCache;

/**
 * Korzeń kompozycji magazynu. Punkt wejścia testów - nie zmieniaj sygnatury konstruktora ani metody
 * {@link #stockLevels()}.
 */
public class WarehouseAssembly {
    private final StockRepository stock;
    private final PurchasingClient purchasing;
    private final StorefrontCache cache;
    private final Mailer mailer;

    public WarehouseAssembly(StockRepository stock, PurchasingClient purchasing, StorefrontCache cache,
                             Mailer mailer) {
        this.stock = stock;
        this.purchasing = purchasing;
        this.cache = cache;
        this.mailer = mailer;
    }

    public StockOperations stockLevels() {
        return new StockLevelService(stock, purchasing, cache, mailer);
    }
}
