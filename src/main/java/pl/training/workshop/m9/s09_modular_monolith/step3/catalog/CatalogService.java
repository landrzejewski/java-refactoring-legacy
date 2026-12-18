package pl.training.workshop.m9.s09_modular_monolith.step3.catalog;

import pl.training.workshop.m9.s09_modular_monolith.step3.common.LegacyDb;

public class CatalogService {
    public void addProduct(String sku, String name, double price, int category, int stock) {
        LegacyDb.PRODUCTS.put(sku, new Object[]{sku, name, price, category, stock});
    }
}
