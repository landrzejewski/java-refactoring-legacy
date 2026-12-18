package pl.training.exercises.m9.ex06_stock_ownership.solution.inventory;

/** Model opublikowany magazynu: stan produktu dla innych modułów. Kolumny tabeli zostają w module. */
public record StockLevel(String sku, String name, int available) {
}
