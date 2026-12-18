package pl.training.workshop.m9.s07_aggregate.start;

import pl.training.workshop.m9.s07_aggregate.OrderClosed;

/** Panel opiekuna klienta. „Opiekun wie, co robi”, więc panel pilnuje tylko statusu. */
class AdminPanel {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;

    AdminPanel(PurchaseOrderRepository orders, Catalog catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    void addLine(String orderId, String sku, int quantity) {
        PurchaseOrder order = orders.load(orderId);
        if ("PAID".equals(order.getStatus())) {
            throw new OrderClosed(orderId);
        }
        Product product = catalog.find(sku);
        order.getLines().add(new OrderLine(product, quantity, product.getPrice()));
        product.setStock(product.getStock() - quantity);
        orders.save(order);
    }
}
