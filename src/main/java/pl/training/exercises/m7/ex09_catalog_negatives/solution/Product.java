package pl.training.exercises.m7.ex09_catalog_negatives.solution;

import java.math.BigDecimal;

/**
 * Rozwiązanie: nazwy twierdzące. Pole {@code discountable} zmieniło nazwę razem z odwróceniem wartości
 * w konstruktorze. Parametr konstruktora zostaje w starym znaczeniu, bo to dane z systemu magazynowego.
 */
class Product {
    private final String sku;
    private final BigDecimal price;
    private final int stock;
    private final boolean discountable;

    Product(String sku, BigDecimal price, int stock, boolean notDiscountable) {
        this.sku = sku;
        this.price = price;
        this.stock = stock;
        this.discountable = !notDiscountable;
    }

    String sku() {
        return sku;
    }

    BigDecimal price() {
        return price;
    }

    int stock() {
        return stock;
    }

    /** Dokładne zaprzeczenie dawnego {@code stock <= 0}: {@code stock > 0}, a nie {@code stock >= 0}. */
    boolean isAvailable() {
        return stock > 0;
    }

    boolean isDiscountable() {
        return discountable;
    }
}
