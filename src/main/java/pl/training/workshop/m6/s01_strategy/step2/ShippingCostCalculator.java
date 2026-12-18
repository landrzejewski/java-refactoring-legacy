package pl.training.workshop.m6.s01_strategy.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Krok 2: pierwsza implementacja interfejsu strategii wywołuje dotychczasowy kod (slajd 6, „Przebieg
 * refaktoryzacji do wzorca”, punkt 2). Metoda dostawy stała się polem, bo interfejs przyjmuje tylko zamówienie.
 */
record ShippingCostCalculator(String method) implements ShippingPolicy {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");
    private static final BigDecimal LOCKER_FEE = new BigDecimal("9.99");
    private static final BigDecimal FREE_LIMIT = new BigDecimal("200.00");

    @Override
    public BigDecimal cost(Order order) {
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
