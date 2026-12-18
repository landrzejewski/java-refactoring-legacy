package pl.training.workshop.m9.s02_anemic_model.step1;

import java.math.BigDecimal;

/** Pozycja zamówienia. */
public class OrderLine {
    private final String sku;
    private final int quantity;
    private final BigDecimal unitPrice;

    public OrderLine(String sku, int quantity, BigDecimal unitPrice) {
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
