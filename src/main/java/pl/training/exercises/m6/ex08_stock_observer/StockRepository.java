package pl.training.exercises.m6.ex08_stock_observer;

/** Stany magazynowe. Nie zmieniaj. */
public interface StockRepository {
    int level(String sku);

    void save(String sku, int level);
}
