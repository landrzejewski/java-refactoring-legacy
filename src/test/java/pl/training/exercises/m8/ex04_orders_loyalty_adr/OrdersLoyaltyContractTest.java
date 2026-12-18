package pl.training.exercises.m8.ex04_orders_loyalty_adr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Kontrakt zachowania: punkty naliczane za zamówienia są takie same przed zmianą zależności i po niej. */
abstract class OrdersLoyaltyContractTest {

    /** Hook: punkt wejścia {@code ShopModules.create()}. */
    protected abstract Shop shop();

    @Test
    @DisplayName("zamówienie nalicza 1 punkt za każde pełne 10 zł, punkty się sumują")
    void orderAddsPoints() {
        Shop shop = shop();
        shop.placeOrder("C1", new BigDecimal("129.99"));
        shop.placeOrder("C1", new BigDecimal("10.00"));
        assertEquals(13, shop.points("C1"));
        assertEquals(0, shop.points("C2"));
    }
}
