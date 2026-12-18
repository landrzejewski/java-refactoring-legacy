package pl.training.exercises.m9.ex03_pricing_module;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Kontrakt ćwiczenia: operacje sklepu, przez które testy rozmawiają z wariantem. Nie zmieniaj go.
 */
public interface Storefront {
    void addProduct(String sku, String name);

    /** Cena regularna produktu. */
    void changePrice(String sku, BigDecimal price);

    /** Promocja obowiązuje do {@code lastDay} włącznie. */
    void startPromotion(String sku, BigDecimal promoPrice, LocalDate lastDay);

    /**
     * Wiersz strony produktu: {@code "Kubek | 19.99 zł"}, {@code "Kubek | 14.99 zł (promocja do 2026-12-24)"}
     * albo {@code "Kubek | cena niedostępna"}.
     */
    String productPage(String sku, LocalDate today);

    /**
     * Wartość pozycji koszyka: cena obowiązująca danego dnia razy ilość.
     *
     * @throws IllegalStateException {@code "no price for <sku>"}, gdy produkt nie ma ceny
     */
    BigDecimal cartLine(String sku, int quantity, LocalDate today);
}
