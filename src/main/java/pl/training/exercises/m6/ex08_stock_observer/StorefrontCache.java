package pl.training.exercises.m6.ex08_stock_observer;

/** Pamięć podręczna witryny sklepu: po zmianie stanu trzeba usunąć z niej kartę produktu. Nie zmieniaj. */
public interface StorefrontCache {
    void evict(String sku);
}
