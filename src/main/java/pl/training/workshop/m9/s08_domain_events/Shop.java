package pl.training.workshop.m9.s08_domain_events;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje sklepu i odczyty stanu modułów, przez które testy rozmawiają z każdym wariantem.
 * Nie zmieniaj go - refaktoryzacja dzieje się w pakietach wariantów.
 */
public interface Shop {
    void placeOrder(String orderId, String customerId, BigDecimal total);

    /** Obciąża kartę i oznacza zamówienie jako opłacone. Pozostałe moduły reagują na płatność. */
    void pay(String orderId);

    void ship(String orderId);

    /**
     * Jeden przebieg przekaźnika skrzynki nadawczej (zadanie uruchamiane cyklicznie, slajd 9.8). W wariantach
     * bez skrzynki nie ma nic do dostarczenia, więc metoda nic nie robi.
     */
    void deliverPendingEvents();

    /** {@code NEW}, {@code PAID} albo {@code SHIPPED}. */
    String orderStatus(String orderId);

    int points(String customerId);

    int shipmentsScheduled(String orderId);
}
