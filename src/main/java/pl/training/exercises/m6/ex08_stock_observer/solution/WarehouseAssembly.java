package pl.training.exercises.m6.ex08_stock_observer.solution;

import pl.training.exercises.m6.ex08_stock_observer.Mailer;
import pl.training.exercises.m6.ex08_stock_observer.PurchasingClient;
import pl.training.exercises.m6.ex08_stock_observer.StockOperations;
import pl.training.exercises.m6.ex08_stock_observer.StockRepository;
import pl.training.exercises.m6.ex08_stock_observer.StorefrontCache;

/**
 * Korzeń kompozycji magazynu: tu zapada decyzja, kto słucha zmian stanu, i w jakiej kolejności
 * (tej samej co wywołania w starym kodzie).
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
        StockLevelService service = new StockLevelService(stock);
        service.subscribe(new StorefrontCacheListener(cache));
        service.subscribe(new ReorderListener(purchasing));
        service.subscribe(new LowStockMailListener(mailer));
        return service;
    }
}
