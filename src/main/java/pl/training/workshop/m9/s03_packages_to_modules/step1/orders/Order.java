package pl.training.workshop.m9.s03_packages_to_modules.step1.orders;

import java.math.BigDecimal;

/** Zamówienie. Publiczne, bo korzystają z niego pakiety repository i service. */
public class Order {
    private final String id;
    private final String customerId;
    private final String productId;
    private final int quantity;
    private final BigDecimal total;

    public Order(String id, String customerId, String productId, int quantity, BigDecimal total) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
