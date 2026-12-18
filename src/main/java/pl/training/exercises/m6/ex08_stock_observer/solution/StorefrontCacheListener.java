package pl.training.exercises.m6.ex08_stock_observer.solution;

import pl.training.exercises.m6.ex08_stock_observer.StorefrontCache;

/** Każda zmiana stanu unieważnia kartę produktu na witrynie. */
record StorefrontCacheListener(StorefrontCache cache) implements StockListener {
    @Override
    public void onDecreased(StockDecreased event) {
        cache.evict(event.sku());
    }
}
