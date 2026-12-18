package pl.training.exercises.m7.ex01_low_stock_alert;

/** Stan magazynowy produktu i próg, poniżej którego kierownik magazynu dostaje SMS. Nie zmieniaj. */
public record StockLevel(String sku, int available, int threshold) {
}
