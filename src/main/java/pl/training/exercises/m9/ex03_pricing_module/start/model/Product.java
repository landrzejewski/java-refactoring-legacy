package pl.training.exercises.m9.ex03_pricing_module.start.model;

/** Produkt katalogu. */
public class Product {
    private final String sku;
    private final String name;

    public Product(String sku, String name) {
        this.sku = sku;
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }
}
