package pl.training.exercises.m2.ex08_stock_reorder;

/** Stan towaru: dostępne sztuki, minimum i wielkość zamówienia uzupełniającego. Nie zmieniaj. */
public record StockLevel(String sku, int available, int minimum, int reorderQuantity) {
}
