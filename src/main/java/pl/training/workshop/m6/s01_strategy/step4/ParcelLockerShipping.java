package pl.training.workshop.m6.s01_strategy.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Order;

/**
 * Strategia konkretna z własnymi danymi: próg darmowej dostawy i opłata należą tylko do paczkomatu.
 * Pola są niezmienne, więc jedną instancję mogą współdzielić wszystkie kasy i wątki.
 */
record ParcelLockerShipping(BigDecimal freeLimit, BigDecimal fee) implements ShippingPolicy {
    @Override
    public BigDecimal cost(Order order) {
        // >= jak w start: zamówienie dokładnie za próg ma dostawę gratis
        return order.total().compareTo(freeLimit) >= 0 ? BigDecimal.ZERO : fee;
    }
}
