package pl.training.workshop.m4.s11_basic_sequence.step6;

import java.math.BigDecimal;

/**
 * Krok 6: pola prywatne, stan zmienia się tylko przez {@code take} (4.7), a pytanie o dostępność ma nazwę
 * ({@code hasAtLeast}, 4.9). Nikt poza produktem nie odejmuje już sztuk od stanu.
 */
class Product {
    private static final int LOW_STOCK_LEVEL = 5;

    private final String sku;
    private final String name;
    private final BigDecimal price;
    private int stock;

    Product(String sku, String name, BigDecimal price, int stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    String sku() {
        return sku;
    }

    String name() {
        return name;
    }

    int stock() {
        return stock;
    }

    BigDecimal priceFor(int quantity) {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    boolean hasAtLeast(int quantity) {
        return stock >= quantity;
    }

    void take(int quantity) {
        stock -= quantity;
    }

    boolean isLowStock() {
        return stock < LOW_STOCK_LEVEL;
    }
}
