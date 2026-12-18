package pl.training.exercises.m9.ex01_free_shipping_boundary.solution.shipping;

import java.math.BigDecimal;

/** Cennik działu wysyłki. Pakietowy: zna go tylko moduł wysyłki. */
final class ShippingRates {
    static final BigDecimal STANDARD_FEE = new BigDecimal("14.99");
    static final BigDecimal EXPRESS_FEE = new BigDecimal("24.99");
    static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("200.00");

    private ShippingRates() {
    }
}
