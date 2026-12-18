package pl.training.workshop.m6.s01_strategy.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Order;

/** Przyszła strategia: na razie dosłownie przeniesiony warunek z kasy, razem ze stałymi, których używa. */
class ShippingCostCalculator {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");
    private static final BigDecimal LOCKER_FEE = new BigDecimal("9.99");
    private static final BigDecimal FREE_LIMIT = new BigDecimal("200.00");

    BigDecimal cost(Order order, String method) {
        if (method.equals("COURIER")) {
            return COURIER_FEE;
        } else if (method.equals("PARCEL_LOCKER")) {
            return order.total().compareTo(FREE_LIMIT) >= 0 ? BigDecimal.ZERO : LOCKER_FEE;
        } else if (method.equals("PICKUP")) {
            return BigDecimal.ZERO;
        }
        throw new IllegalArgumentException("unknown method: " + method);
    }
}
