package pl.training.exercises.m9.ex01_free_shipping_boundary.start.shipping;

import java.math.BigDecimal;

/** Cennik działu wysyłki. Publiczne stałe: każdy moduł może je przeczytać i sam zastosować. */
public class ShippingRates {
    public static final BigDecimal STANDARD_FEE = new BigDecimal("14.99");
    public static final BigDecimal EXPRESS_FEE = new BigDecimal("24.99");
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("200.00");
}
