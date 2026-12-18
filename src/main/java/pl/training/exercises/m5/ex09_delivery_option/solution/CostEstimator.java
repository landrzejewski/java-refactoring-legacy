package pl.training.exercises.m5.ex09_delivery_option.solution;

import java.math.BigDecimal;

/**
 * Koszt dostawy: wyczerpujący {@code switch} bez {@code default}. Dawna cena „uśredniona” dla nieznanego sposobu
 * dostawy zniknęła razem z przypadkiem, którego już nie ma.
 */
public class CostEstimator {
    private static final BigDecimal COURIER = new BigDecimal("16.99");
    private static final BigDecimal LOCKER = new BigDecimal("11.99");

    public BigDecimal cost(DeliveryOption option) {
        return switch (option) {
            case Courier courier -> COURIER;
            case Locker locker -> LOCKER;
            case Pickup pickup -> BigDecimal.ZERO;
        };
    }
}
