package pl.training.exercises.m7.ex09_catalog_negatives;

import java.math.BigDecimal;
import java.util.List;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface CatalogOperations {
    /** Produkt w formacie z systemu magazynowego: flaga {@code notDiscountable} w starym znaczeniu. */
    void addProduct(String sku, BigDecimal price, int stock, boolean notDiscountable);

    void addInvoice(String customerId, String number, boolean paid);

    boolean canAddToCart(String sku);

    /** SKU produktów, których nie można dziś kupić, w kolejności dodania. */
    List<String> outOfStock();

    /** Cena po rabacie procentowym (produkty wyłączone z rabatów płacą cenę katalogową). */
    BigDecimal price(String sku, int discountPercent);

    /** Klient z nieopłaconą fakturą nie może złożyć kolejnego zamówienia. */
    boolean canPlaceOrder(String customerId);

    /** Eksport do porównywarki cen. Klucze należą do formatu danych. */
    String productJson(String sku);
}
