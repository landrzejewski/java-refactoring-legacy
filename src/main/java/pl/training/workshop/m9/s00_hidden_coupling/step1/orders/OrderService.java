package pl.training.workshop.m9.s00_hidden_coupling.step1.orders;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;
import pl.training.workshop.m9.s00_hidden_coupling.step1.catalog.CatalogService;
import pl.training.workshop.m9.s00_hidden_coupling.step1.catalog.Product;

/** Zamówienia: tabela {@code orders}, status zapisany jednoliterowym kodem ({@code N} - nowe). */
public class OrderService {
    private final Database db;
    private final CatalogService catalog;
    private int sequence;

    public OrderService(Database db, CatalogService catalog) {
        this.db = db;
        this.catalog = catalog;
    }

    public String placeOrder(String customerId, String sku, int quantity) {
        Product product = catalog.find(sku);
        if (product.getStock() < quantity) {
            throw new IllegalStateException("out of stock: " + sku);
        }
        // stan magazynu zmniejszamy sami, bezpośrednio w tabeli produktów
        db.update("products", sku, "stock", product.getStock() - quantity);
        sequence++;
        String id = "O-" + sequence;
        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        db.insert("orders", id, Map.of("id", id, "customer_id", customerId, "sku", sku, "quantity", quantity,
                "total", total, "status", "N"));
        return id;
    }
}
