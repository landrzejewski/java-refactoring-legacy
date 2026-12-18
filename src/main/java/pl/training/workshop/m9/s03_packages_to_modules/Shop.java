package pl.training.workshop.m9.s03_packages_to_modules;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje sklepu, przez które testy rozmawiają z każdym wariantem. Nie zmieniaj go -
 * refaktoryzacja dotyczy podziału na pakiety i modułu, a zachowanie widziane z zewnątrz zostaje takie samo.
 */
public interface Shop {
    /** Przyjęcie towaru na magazyn. */
    void receiveStock(String productId, int quantity);

    /**
     * Składa zamówienie na jeden produkt: rezerwuje stan i nalicza punkty lojalnościowe (1 pkt za każde pełne 10 zł).
     *
     * @return numer zamówienia
     * @throws IllegalStateException {@code "out of stock <productId>"}, gdy towaru brakuje
     */
    String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice);

    int availableStock(String productId);

    int pointsOf(String customerId);
}
