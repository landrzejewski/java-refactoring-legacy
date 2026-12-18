package pl.training.workshop.m4.s08_encapsulate_collection;

import java.math.BigDecimal;

/** Pozycja zamówienia. Kontrakt sceny - nie zmieniaj. */
public record OrderLine(String sku, int quantity, BigDecimal unitPrice) {
    public BigDecimal amount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
