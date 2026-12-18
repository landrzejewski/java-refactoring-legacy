package pl.training.exercises.m3.ex01a_free_shipping.solution;

import java.math.BigDecimal;
import java.util.List;

/** Koszyk. O darmowej dostawie rozstrzyga {@link FreeShippingRule}. */
class CartPage {
    private final FreeShippingRule rule;

    CartPage(FreeShippingRule rule) {
        this.rule = rule;
    }

    BigDecimal shipping(List<BigDecimal> linePrices) {
        return rule.shipping(rule.subtotal(linePrices));
    }
}
