package pl.training.workshop.m9.s07_aggregate.step3;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s07_aggregate.BeforeSave;
import pl.training.workshop.m9.s07_aggregate.OrderSnapshot;
import pl.training.workshop.m9.s07_aggregate.Purchasing;

/** Składa wariant z części. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class PurchasingApp implements Purchasing {
    private final Catalog catalog;
    private final Inventory inventory;
    private final PurchaseOrderRepository orders;
    private final CheckoutService checkout;
    private final ImportService imports;
    private final AdminPanel admin;

    public PurchasingApp(Map<String, BigDecimal> prices, Map<String, Integer> stock, BeforeSave beforeSave) {
        this.catalog = new Catalog(prices);
        this.inventory = new Inventory(stock);
        this.orders = new PurchaseOrderRepository(beforeSave);
        this.checkout = new CheckoutService(orders, catalog, inventory);
        this.imports = new ImportService(orders, catalog, inventory);
        this.admin = new AdminPanel(orders, catalog, inventory);
    }

    @Override
    public void openOrder(String orderId, BigDecimal approvedLimit) {
        orders.save(new PurchaseOrder(orderId, new Money(approvedLimit)));
    }

    @Override
    public void addAtCheckout(String orderId, String sku, int quantity) {
        checkout.addLine(orderId, sku, quantity);
    }

    @Override
    public List<String> importFile(String orderId, List<String> rows) {
        return imports.importFile(orderId, rows);
    }

    @Override
    public void addInAdminPanel(String orderId, String sku, int quantity) {
        admin.addLine(orderId, sku, quantity);
    }

    @Override
    public void markPaid(String orderId) {
        checkout.markPaid(orderId);
    }

    @Override
    public OrderSnapshot order(String orderId) {
        PurchaseOrder order = orders.load(orderId);
        return new OrderSnapshot(order.getId(), order.getStatus(),
                order.lines().stream().map(line -> line.productId().value() + " x" + line.quantity()).toList(),
                order.getTotal().amount());
    }

    @Override
    public int stock(String sku) {
        return inventory.available(new ProductId(sku));
    }
}
