package pl.training.workshop.m5.s10_compatibility_bridge;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: rejestr reguł rabatowych widziany przez testy. Implementuje go klasa
 * {@code DiscountRuleRegistry} każdego wariantu (konstruktor bezargumentowy i metoda {@code register(Object)} -
 * nie zmieniaj ich, korzysta z nich zewnętrzny {@code PromoModule}).
 */
public interface DiscountCatalog {
    /** Suma rabatów ze wszystkich reguł, które obsługują rzeczywisty typ zamówienia. */
    BigDecimal discountFor(Order order);

    /** Rejestracje w postaci „NazwaReguły -> NazwaTypuZamówienia”, posortowane. */
    List<String> registrations();
}
