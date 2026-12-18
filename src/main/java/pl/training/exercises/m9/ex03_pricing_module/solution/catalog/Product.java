package pl.training.exercises.m9.ex03_pricing_module.solution.catalog;

/** Produkt katalogu - wnętrze modułu. */
class Product {
    private final String sku;
    private final String name;

    Product(String sku, String name) {
        this.sku = sku;
        this.name = name;
    }

    String getSku() {
        return sku;
    }

    String getName() {
        return name;
    }
}
