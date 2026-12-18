package pl.training.workshop.m6.s01_strategy.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Krok 3: każda gałąź warunku stała się strategią konkretną (slajd 6.1, mechanika, punkt 4). Warunek jeszcze
 * zostaje, ale już tylko wybiera strategię i nie liczy kosztu. Gałęzie przenosimy po jednej, z testami po każdej.
 */
record ShippingCostCalculator(String method) implements ShippingPolicy {
    static final ShippingPolicy COURIER = order -> new BigDecimal("14.99");
    static final ShippingPolicy PARCEL_LOCKER = new ParcelLockerShipping(new BigDecimal("200.00"), new BigDecimal("9.99"));
    static final ShippingPolicy PICKUP = order -> BigDecimal.ZERO;

    @Override
    public BigDecimal cost(Order order) {
        if (method.equals("COURIER")) {
            return COURIER.cost(order);
        } else if (method.equals("PARCEL_LOCKER")) {
            return PARCEL_LOCKER.cost(order);
        } else if (method.equals("PICKUP")) {
            return PICKUP.cost(order);
        }
        throw new IllegalArgumentException("unknown method: " + method);
    }
}
