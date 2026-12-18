package pl.training.exercises.m8.ex04_orders_loyalty_adr;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: złożenie zamówienia i saldo punktów. Nie zmieniaj.
 * Punkt wejścia wariantu: {@code ShopModules.create()}.
 */
public interface Shop {
    void placeOrder(String customerId, BigDecimal total);

    int points(String customerId);
}
