package pl.training.workshop.m4.s11_basic_sequence.step3;

import java.math.BigDecimal;

/** Produkt z publicznym stanem magazynowym, jak w {@code ShopManager}. */
class Product {
    final String sku;
    final String name;
    final BigDecimal price;
    int stock;

    Product(String sku, String name, BigDecimal price, int stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }
}
