package pl.training.workshop.m9.s07_aggregate.step4;

/** Panel opiekuna klienta. Reguły sprawdza zamówienie - te same co w sklepie. */
class AdminPanel {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;
    private final Inventory inventory;

    AdminPanel(PurchaseOrderRepository orders, Catalog catalog, Inventory inventory) {
        this.orders = orders;
        this.catalog = catalog;
        this.inventory = inventory;
    }

    void addLine(String orderId, String sku, int quantity) {
        ProductId product = new ProductId(sku);
        OptimisticRetry.run(() -> {
            PurchaseOrder order = orders.load(orderId); // każda próba od nowa, na aktualnej wersji
            order.addLine(product, quantity, catalog.find(sku).getPrice());
            orders.save(order);
        });
        inventory.reserve(product, quantity); // poza pętlą ponowień: skutek dla innego agregatu wykonujemy raz
    }
}
