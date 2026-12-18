package pl.training.workshop.m9.s01_boundaries;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje sklepu, przez które testy rozmawiają z każdym wariantem.
 * Implementuje go {@code ShopApp} w pakiecie głównym wariantu - nie zmieniaj interfejsu ani bezparametrowego
 * konstruktora {@code ShopApp()}.
 */
public interface Shop {
    /** Zwraca numer zamówienia, np. {@code O-1}. */
    String placeOrder(String customerId, BigDecimal total);

    void markPaid(String orderId);

    OrderStatus statusOf(String orderId);

    int pointsOf(String customerId);
}
