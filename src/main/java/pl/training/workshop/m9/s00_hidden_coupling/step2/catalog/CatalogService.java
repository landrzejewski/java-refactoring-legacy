package pl.training.workshop.m9.s00_hidden_coupling.step2.catalog;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;

/** Katalog: zapisuje produkty w tabeli {@code products} i odtwarza z niej wspólny {@link Product}. */
public class CatalogService {
    private final Database db;

    public CatalogService(Database db) {
        this.db = db;
    }

    public void addProduct(String sku, String name, BigDecimal price, BigDecimal taxRate, int stock) {
        db.insert("products", sku, Map.of("sku", sku, "name", name, "price", price, "stock", stock,
                "location", "A-01", "tax_rate", taxRate));
    }

    public Product find(String sku) {
        Map<String, Object> row = db.select("products", sku);
        if (row == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        Product product = new Product();
        product.setSku((String) row.get("sku"));
        product.setName((String) row.get("name"));
        product.setPrice((BigDecimal) row.get("price"));
        product.setStock((int) row.get("stock"));
        product.setWarehouseLocation((String) row.get("location"));
        product.setTaxRate((BigDecimal) row.get("tax_rate"));
        return product;
    }
}
