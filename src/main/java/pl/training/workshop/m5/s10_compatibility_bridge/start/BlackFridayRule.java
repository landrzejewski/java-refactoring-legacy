package pl.training.workshop.m5.s10_compatibility_bridge.start;

import java.math.BigDecimal;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/** Reguła zespołu promocji: 20 zł rabatu od każdego zamówienia. */
public class BlackFridayRule {
    private static final BigDecimal PROMO_DISCOUNT = new BigDecimal("20.00");

    public BigDecimal apply(Order order) {
        return PROMO_DISCOUNT;
    }
}
