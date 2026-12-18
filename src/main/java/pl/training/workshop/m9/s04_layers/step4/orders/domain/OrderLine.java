package pl.training.workshop.m9.s04_layers.step4.orders.domain;

import java.math.BigDecimal;

/**
 * Pozycja zamówienia - obiekt wartości. Celowo bez walidacji ilości w konstruktorze: reguła ilości jest
 * sprawdzana przez {@code Order.place} po regułach całego zamówienia, tak jak w start (kolejność błędów).
 */
public record OrderLine(String sku, int quantity, BigDecimal unitPrice) {
    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
