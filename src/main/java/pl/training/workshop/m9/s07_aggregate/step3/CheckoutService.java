package pl.training.workshop.m9.s07_aggregate.step3;

/** Zamówienia składane przez klienta w sklepie. Reguły sprawdza zamówienie. */
class CheckoutService {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;
    private final Inventory inventory;

    CheckoutService(PurchaseOrderRepository orders, Catalog catalog, Inventory inventory) {
        this.orders = orders;
        this.catalog = catalog;
        this.inventory = inventory;
    }

    void addLine(String orderId, String sku, int quantity) {
        ProductId product = new ProductId(sku);
        PurchaseOrder order = orders.load(orderId);
        order.addLine(product, quantity, catalog.find(sku).getPrice());
        orders.save(order);
        inventory.reserve(product, quantity); // inny agregat: osobne wywołanie, po zapisaniu zamówienia
    }

    void markPaid(String orderId) {
        PurchaseOrder order = orders.load(orderId);
        order.markPaid();
        orders.save(order);
    }
}
