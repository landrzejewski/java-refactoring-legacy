package pl.training.exercises.m5.ex09_delivery_option.start;

import java.math.BigDecimal;

/** Koszt dostawy pokazywany w koszyku. Sygnatura {@code cost(DeliveryOption)} - nie zmieniaj. */
public class CostEstimator {
    private static final BigDecimal COURIER = new BigDecimal("16.99");
    private static final BigDecimal LOCKER = new BigDecimal("11.99");
    private static final BigDecimal FALLBACK = new BigDecimal("14.99");

    public BigDecimal cost(DeliveryOption option) {
        if (option instanceof Courier) {
            return COURIER;
        } else if (option instanceof Locker) {
            return LOCKER;
        } else if (option instanceof Pickup) {
            return BigDecimal.ZERO;
        }
        // „żeby koszyk się nie wysypał” - nowy sposób dostawy dostanie po cichu cenę uśrednioną
        return FALLBACK;
    }
}
