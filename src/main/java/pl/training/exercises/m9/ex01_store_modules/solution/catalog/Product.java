package pl.training.exercises.m9.ex01_store_modules.solution.catalog;

import java.math.BigDecimal;

final class Product {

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

    void take(int quantity) {
        if (quantity > stock) {
            throw new IllegalStateException("not enough " + sku);
        }
        stock -= quantity;
    }

    void putBack(int quantity) {
        stock += quantity;
    }

    String sku() {
        return sku;
    }

    String name() {
        return name;
    }

    BigDecimal price() {
        return price;
    }

    int stock() {
        return stock;
    }
}
