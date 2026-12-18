package pl.training.exercises.m4.ex04_inventory_names;

/**
 * Kontrakt ćwiczenia: publiczne API stanów magazynowych. Z {@code chk} korzystają zespoły sklepu i
 * marketplace'u (w ćwiczeniu: testy), więc ta nazwa musi działać po każdej zmianie. Nie zmieniaj.
 */
public interface InventoryApi {
    void receive(String sku, int quantity);

    /** Czy na stanie jest co najmniej tyle sztuk. Nazwa historyczna. */
    boolean chk(String sku, int quantity);

    /** Stany w CSV dla hurtowni danych. Nagłówek jest stałym formatem - hurtownia czyta kolumny po nazwie. */
    String exportCsv();
}
