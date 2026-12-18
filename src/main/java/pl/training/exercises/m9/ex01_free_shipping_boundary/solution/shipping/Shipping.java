package pl.training.exercises.m9.ex01_free_shipping_boundary.solution.shipping;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex01_free_shipping_boundary.Delivery;

/**
 * Wejście modułu wysyłki. Reguła darmowej dostawy jest tu w jednym miejscu, przy cenniku, u działu,
 * który ją zmienia. Moduł zamówień pyta o wynik, nie o stałe.
 */
public class Shipping {

    /** Ekspres zawsze płatny; standard darmowy od progu włącznie. */
    public BigDecimal feeFor(BigDecimal goodsValue, Delivery delivery) {
        if (delivery == Delivery.EXPRESS) {
            return ShippingRates.EXPRESS_FEE;
        }
        return qualifiesForFreeShipping(goodsValue) ? BigDecimal.ZERO : ShippingRates.STANDARD_FEE;
    }

    public BigDecimal missingForFreeShipping(BigDecimal goodsValue) {
        return qualifiesForFreeShipping(goodsValue)
                ? BigDecimal.ZERO
                : ShippingRates.FREE_SHIPPING_THRESHOLD.subtract(goodsValue);
    }

    private boolean qualifiesForFreeShipping(BigDecimal goodsValue) {
        return goodsValue.compareTo(ShippingRates.FREE_SHIPPING_THRESHOLD) >= 0;
    }
}
