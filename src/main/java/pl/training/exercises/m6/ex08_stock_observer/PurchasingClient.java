package pl.training.exercises.m6.ex08_stock_observer;

/** Dział zakupów: zamówienie towaru u dostawcy. Może zgłosić wyjątek, gdy system zakupów nie działa. Nie zmieniaj. */
public interface PurchasingClient {
    void reorder(String sku, int quantity);
}
