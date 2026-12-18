package pl.training.workshop.m9.s07_aggregate.start;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.OrderClosed;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/** Zamówienia składane przez klienta w sklepie - jedyne miejsce, które sprawdza wszystkie trzy reguły. */
class CheckoutService {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;

    CheckoutService(PurchaseOrderRepository orders, Catalog catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    void addLine(String orderId, String sku, int quantity) {
        PurchaseOrder order = orders.load(orderId);
        if (!order.getStatus().equals("OPEN")) {
            throw new OrderClosed(orderId);
        }
        if (order.getLines().size() >= 20) {
            throw new TooManyLines(orderId);
        }
        Product product = catalog.find(sku);
        order.getLines().add(new OrderLine(product, quantity, product.getPrice()));
        if (order.getTotal().isGreaterThan(order.getApprovedLimit())) {
            order.getLines().remove(order.getLines().size() - 1); // wycofanie: pozycja trafiła na listę przed sprawdzeniem
            throw new LimitExceeded(orderId);
        }
        product.setStock(product.getStock() - quantity);
        orders.save(order);
    }

    void markPaid(String orderId) {
        PurchaseOrder order = orders.load(orderId);
        order.setStatus("PAID");
        orders.save(order);
    }
}
