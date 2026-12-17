package pl.training.exercises.m9.ex01_store_modules.start.model;

import java.math.BigDecimal;

public class Product {

    private String sku;
    private String name;
    private BigDecimal price;
    private int stock;

    public Product(String sku, String name, BigDecimal price, int stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
