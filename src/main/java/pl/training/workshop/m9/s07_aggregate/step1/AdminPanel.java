package pl.training.workshop.m9.s07_aggregate.step1;

/** Panel opiekuna klienta. Reguły sprawdza zamówienie - te same co w sklepie. */
class AdminPanel {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;

    AdminPanel(PurchaseOrderRepository orders, Catalog catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    void addLine(String orderId, String sku, int quantity) {
        PurchaseOrder order = orders.load(orderId);
        Product product = catalog.find(sku);
        order.addLine(product, quantity, product.getPrice());
        product.setStock(product.getStock() - quantity);
        orders.save(order);
    }
}
