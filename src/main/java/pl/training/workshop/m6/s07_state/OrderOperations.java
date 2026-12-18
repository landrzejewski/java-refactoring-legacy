package pl.training.workshop.m6.s07_state;

/**
 * Kontrakt sceny: operacje zamówienia, przez które testy rozmawiają z każdym wariantem (start, step1...).
 * Nie zmieniaj go - refaktoryzacja dzieje się wewnątrz klasy {@code Order} w pakietach wariantów.
 */
public interface OrderOperations {
    void pay();

    void ship();

    void cancel();

    OrderStatus status();
}
