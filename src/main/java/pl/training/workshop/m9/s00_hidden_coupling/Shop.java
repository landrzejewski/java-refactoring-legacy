package pl.training.workshop.m9.s00_hidden_coupling;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje sklepu, przez które testy rozmawiają z każdym wariantem.
 * Implementuje go {@code ShopApp} w pakiecie głównym wariantu - nie zmieniaj ani interfejsu, ani konstruktora
 * {@code ShopApp(Database, PaymentGateway)}.
 */
public interface Shop {
    void addProduct(String sku, String name, BigDecimal price, BigDecimal taxRate, int stock);

    void registerCustomer(String customerId, String email, boolean loyaltyMember);

    /** Zwraca numer zamówienia, np. {@code O-1}. */
    String placeOrder(String customerId, String sku, int quantity);

    void pay(String orderId);

    String dailyReport();
}
