package pl.training.exercises.m9.ex01_store_modules.solution.catalog;

import java.math.BigDecimal;
import java.util.Optional;

/** API modułu katalogu. Tylko katalog zmienia stan magazynu. */
public final class Catalog {

    private final ProductRepository products = new ProductRepository();

    public void addProduct(String sku, String name, BigDecimal price, int stock) {
        products.save(new Product(sku, name, price, stock));
    }

    public int stock(String sku) {
        return products.find(sku).map(Product::stock).orElse(0);
    }

    public Optional<ProductOffer> offer(String sku) {
        return products.find(sku).map(product -> new ProductOffer(product.sku(), product.name(), product.price(), product.stock()));
    }

    public void take(String sku, int quantity) {
        product(sku).take(quantity);
    }

    public void putBack(String sku, int quantity) {
        product(sku).putBack(quantity);
    }

    private Product product(String sku) {
        return products.find(sku).orElseThrow(() -> new IllegalArgumentException("unknown product " + sku));
    }
}
