package pl.training.workshop.m9.s03_packages_to_modules.step4.orders;

import java.math.BigDecimal;

/** Zamówienie - wewnętrzny model modułu zamówień, niewidoczny poza pakietem. */
class Order {
    private final String id;
    private final String customerId;
    private final String productId;
    private final int quantity;
    private final BigDecimal total;

    Order(String id, String customerId, String productId, int quantity, BigDecimal total) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.total = total;
    }

    String getId() {
        return id;
    }

    String getCustomerId() {
        return customerId;
    }

    String getProductId() {
        return productId;
    }

    int getQuantity() {
        return quantity;
    }

    BigDecimal getTotal() {
        return total;
    }
}
