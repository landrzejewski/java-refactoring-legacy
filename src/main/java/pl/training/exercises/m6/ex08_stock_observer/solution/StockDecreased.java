package pl.training.exercises.m6.ex08_stock_observer.solution;

/** Zdarzenie: stan produktu spadł. {@code belowMinimum} to reguła magazynu, liczona raz, w podmiocie. */
public record StockDecreased(String sku, int level, boolean belowMinimum) {
}
