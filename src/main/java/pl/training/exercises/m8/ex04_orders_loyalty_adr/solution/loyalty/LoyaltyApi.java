package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty;

import java.math.BigDecimal;

/** Opublikowany interfejs modułu lojalności - jedyne, czego inne moduły powinny używać. */
public interface LoyaltyApi {
    void recordPurchase(String customerId, BigDecimal total);

    int balance(String customerId);
}
