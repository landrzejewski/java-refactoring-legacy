package pl.training.exercises.m6.ex13_return_lines;

/** Magazyn: przyjęcie zwróconych sztuk z powrotem na stan. */
public interface Warehouse {
    void restock(String sku, int quantity);
}
