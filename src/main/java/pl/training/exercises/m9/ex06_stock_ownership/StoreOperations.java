package pl.training.exercises.m9.ex06_stock_ownership;

import java.util.LinkedHashMap;

/**
 * Kontrakt ćwiczenia: operacje sklepu, przez które testy rozmawiają z każdym wariantem.
 * Punkt wejścia wariantu to {@code StoreApp} z konstruktorem bezparametrowym - nie zmieniaj go.
 */
public interface StoreOperations {
    /** Panel administratora: nowy produkt z początkowym stanem magazynowym. */
    void addProduct(String sku, String name, int onHand);

    /** Składa zamówienie (SKU -&gt; liczba sztuk, w kolejności pozycji). Brak towaru: żadna pozycja nie jest pobrana. */
    String placeOrder(LinkedHashMap<String, Integer> lines);

    /** Przyjmuje zwrot. Towar uszkodzony nie wraca do sprzedaży. */
    void acceptReturn(String sku, int quantity, boolean damaged);

    int onHand(String sku);

    /** Raport stanów: wszystkie produkty i lista tych z mniej niż 3 sztukami. */
    String stockReport();
}
