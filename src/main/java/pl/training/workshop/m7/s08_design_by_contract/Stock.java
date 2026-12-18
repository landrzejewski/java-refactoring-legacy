package pl.training.workshop.m7.s08_design_by_contract;

/**
 * Kontrakt sceny: pozycja magazynowa, przez którą testy rozmawiają z każdym wariantem (start, step1...).
 * Nie zmieniaj go - kontrole kontraktu dodajemy wewnątrz {@code StockItem} w pakietach wariantów.
 */
public interface Stock {
    /** Rezerwuje sztuki pod zamówienie. */
    void reserve(int quantity);

    /** Liczba sztuk dostępnych do rezerwacji. Niezmiennik klasy: nigdy mniej niż zero. */
    int available();

    String sku();
}
