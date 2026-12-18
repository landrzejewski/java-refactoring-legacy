package pl.training.exercises.m6.ex08_stock_observer;

/** Kontrakt ćwiczenia: zmniejszenie stanu produktu po wydaniu towaru z magazynu. Nie zmieniaj. */
public interface StockOperations {
    void decrease(String sku, int quantity);
}
