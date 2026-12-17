package pl.training.exercises.m9.ex01_store_modules.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m9.ex01_store_modules.OrderLine;
import pl.training.exercises.m9.ex01_store_modules.StoreApi;
import pl.training.exercises.m9.ex01_store_modules.solution.catalog.Catalog;
import pl.training.exercises.m9.ex01_store_modules.solution.invoicing.Invoicing;
import pl.training.exercises.m9.ex01_store_modules.solution.ordering.Ordering;

/** Warstwa interfejsu: przekazuje żądania do modułów i nie ma własnych reguł. */
final class StoreController implements StoreApi {

    private final Catalog catalog;
    private final Ordering ordering;
    private final Invoicing invoicing;

    StoreController(Catalog catalog, Ordering ordering, Invoicing invoicing) {
        this.catalog = catalog;
        this.ordering = ordering;
        this.invoicing = invoicing;
    }

    @Override
    public void addProduct(String sku, String name, BigDecimal price, int stock) {
        catalog.addProduct(sku, name, price, stock);
    }

    @Override
    public int stock(String sku) {
        return catalog.stock(sku);
    }

    @Override
    public String placeOrder(String customer, List<OrderLine> lines) {
        return ordering.place(customer, lines);
    }

    @Override
    public String cancelOrder(String orderId) {
        return ordering.cancel(orderId);
    }

    @Override
    public String issueInvoice(String orderId) {
        return invoicing.issue(orderId);
    }
}
