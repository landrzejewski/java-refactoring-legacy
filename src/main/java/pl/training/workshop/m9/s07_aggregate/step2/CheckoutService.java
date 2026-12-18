package pl.training.workshop.m9.s07_aggregate.step2;

/** Zamówienia składane przez klienta w sklepie. Reguły sprawdza zamówienie. */
class CheckoutService {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;

    CheckoutService(PurchaseOrderRepository orders, Catalog catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    void addLine(String orderId, String sku, int quantity) {
        PurchaseOrder order = orders.load(orderId);
        Product product = catalog.find(sku);
        order.addLine(new ProductId(sku), quantity, product.getPrice());
        product.setStock(product.getStock() - quantity);
        orders.save(order);
    }

    void markPaid(String orderId) {
        PurchaseOrder order = orders.load(orderId);
        order.markPaid();
        orders.save(order);
    }
}
