package pl.training.workshop.m5.s10_compatibility_bridge.step3;

import java.math.BigDecimal;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/** Reguła zespołu promocji: 20 zł rabatu od każdego zamówienia. */
public class BlackFridayRule implements DiscountRule<Order> {
    private static final BigDecimal PROMO_DISCOUNT = new BigDecimal("20.00");

    @Override
    public Class<Order> supportedType() {
        return Order.class;
    }

    @Override
    public BigDecimal apply(Order order) {
        return PROMO_DISCOUNT;
    }
}
