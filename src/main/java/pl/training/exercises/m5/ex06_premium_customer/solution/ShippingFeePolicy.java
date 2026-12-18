package pl.training.exercises.m5.ex06_premium_customer.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex06_premium_customer.Tier;

/** Koszt dostawy: premium zawsze za darmo, pozostali od 200 zł. */
class ShippingFeePolicy {
    private static final BigDecimal FREE_FROM = new BigDecimal("200.00");
    private static final BigDecimal FEE = new BigDecimal("14.99");

    BigDecimal feeFor(Customer customer, BigDecimal orderTotal) {
        if (customer.tier() == Tier.PREMIUM) {
            return BigDecimal.ZERO;
        }
        return orderTotal.compareTo(FREE_FROM) >= 0 ? BigDecimal.ZERO : FEE;
    }
}
