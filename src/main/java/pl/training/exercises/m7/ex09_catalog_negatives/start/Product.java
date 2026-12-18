package pl.training.exercises.m7.ex09_catalog_negatives.start;

import java.math.BigDecimal;

class Product {
    private final String sku;
    private final BigDecimal price;
    private final int stock;
    private final boolean notDiscountable;

    Product(String sku, BigDecimal price, int stock, boolean notDiscountable) {
        this.sku = sku;
        this.price = price;
        this.stock = stock;
        this.notDiscountable = notDiscountable;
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

    boolean isNotAvailable() {
        return stock <= 0;
    }

    boolean isNotDiscountable() {
        return notDiscountable;
    }
}
