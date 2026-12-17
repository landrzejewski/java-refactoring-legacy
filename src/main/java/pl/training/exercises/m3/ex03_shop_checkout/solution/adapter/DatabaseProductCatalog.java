package pl.training.exercises.m3.ex03_shop_checkout.solution.adapter;

import java.math.BigDecimal;
import java.util.Optional;

import pl.training.exercises.m3.ex03_shop_checkout.Database;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.ProductCatalog;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Product;

/** Adapter wyjściowy: jedyne miejsce, które zna kolumny tabeli products. */
public final class DatabaseProductCatalog implements ProductCatalog {

    private final Database database;

    public DatabaseProductCatalog(Database database) {
        this.database = database;
    }

    @Override
    public Optional<Product> find(String sku) {
        Object[] row = database.selectById("products", sku);
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(new Product((String) row[0], (String) row[1], (BigDecimal) row[2]));
    }
}
