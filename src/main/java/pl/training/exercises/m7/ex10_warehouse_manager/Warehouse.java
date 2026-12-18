package pl.training.exercises.m7.ex10_warehouse_manager;

/**
 * Kontrakt ćwiczenia: publiczne operacje magazynu, przez które testy rozmawiają ze start i z solution.
 * To interfejs fasady - po podziale klasy ma pozostać bez zmian. Nie zmieniaj.
 */
public interface Warehouse {

    /** Kartoteka produktu: dostawca, stan, poziom minimalny i maksymalny, wielkość opakowania, koszt jednostkowy. */
    void addProduct(String sku, String supplierEmail, int stock, int minLevel, int maxLevel, int packSize, double unitCost);

    /** Przyjęcie dostawy. */
    void receive(String sku, int qty);

    /** Kompletacja pozycji zamówienia. Zwraca "OK" albo komunikat zaczynający się od "ERR". */
    String pick(String orderId, String sku, int qty);

    /** Inwentaryzacja: ustawia stan policzony na półce. Zwraca różnicę względem kartoteki. */
    int stocktake(String sku, int counted);

    int stock(String sku);

    /** Raport stanów i wartości magazynu dla kierownika. */
    String report();
}
