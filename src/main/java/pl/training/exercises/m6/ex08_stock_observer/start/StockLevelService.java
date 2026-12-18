package pl.training.exercises.m6.ex08_stock_observer.start;

import pl.training.exercises.m6.ex08_stock_observer.Mailer;
import pl.training.exercises.m6.ex08_stock_observer.PurchasingClient;
import pl.training.exercises.m6.ex08_stock_observer.StockOperations;
import pl.training.exercises.m6.ex08_stock_observer.StockRepository;
import pl.training.exercises.m6.ex08_stock_observer.StorefrontCache;

/**
 * Stany magazynowe. Po każdej zmianie serwis sam powiadamia witrynę, dział zakupów i magazyniera.
 * Tu pracujesz.
 */
public class StockLevelService implements StockOperations {
    private static final int LOW_STOCK = 5;
    private static final int REORDER_QUANTITY = 50;

    private final StockRepository stock;
    private final PurchasingClient purchasing;
    private final StorefrontCache cache;
    private final Mailer mailer;

    public StockLevelService(StockRepository stock, PurchasingClient purchasing, StorefrontCache cache,
                             Mailer mailer) {
        this.stock = stock;
        this.purchasing = purchasing;
        this.cache = cache;
        this.mailer = mailer;
    }

    @Override
    public void decrease(String sku, int quantity) {
        int level = stock.level(sku) - quantity;
        if (level < 0) {
            throw new IllegalStateException("not enough stock for " + sku);
        }
        stock.save(sku, level);
        cache.evict(sku);
        if (level < LOW_STOCK) {
            purchasing.reorder(sku, REORDER_QUANTITY);
            mailer.send("magazyn@shop.example", "Niski stan " + sku + ": " + level);
        }
    }
}
