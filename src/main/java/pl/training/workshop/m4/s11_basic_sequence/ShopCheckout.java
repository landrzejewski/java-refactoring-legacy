package pl.training.workshop.m4.s11_basic_sequence;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: składanie zamówień i dane potrzebne testom charakteryzującym. Istnieje w każdym
 * wariancie. Nie zmieniaj go.
 */
public interface ShopCheckout {
    void addProduct(String sku, String name, BigDecimal price, int stock);

    void addCustomer(String customerId, String email);

    /** Zwraca numer zamówienia {@code ZAM-n}. Błędy zgłasza wyjątkiem. */
    String placeOrder(String customerId, List<String> skus, List<Integer> quantities, String couponCode);

    int stockOf(String sku);

    int ordersOf(String customerId);
}
