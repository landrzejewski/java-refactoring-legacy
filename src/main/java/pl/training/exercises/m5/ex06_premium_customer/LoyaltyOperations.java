package pl.training.exercises.m5.ex06_premium_customer;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: program lojalnościowy. Implementuje go klasa {@code LoyaltyProgram} (konstruktor
 * {@code LoyaltyProgram(Properties)} - nie zmieniaj sygnatury). Nie zmieniaj tego interfejsu.
 */
public interface LoyaltyOperations {
    CustomerView standard(String id, String name);

    CustomerView premium(String id, String name);

    /** Punkty za zakupy: za każde pełne 10 zł tyle punktów, ile podaje konfiguracja dla klienta. */
    int pointsFor(CustomerView customer, BigDecimal amount);

    /** Koszt dostawy zamówienia o podanej wartości. */
    BigDecimal shippingFee(CustomerView customer, BigDecimal orderTotal);
}
