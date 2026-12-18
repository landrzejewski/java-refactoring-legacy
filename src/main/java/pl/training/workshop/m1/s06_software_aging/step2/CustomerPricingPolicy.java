package pl.training.workshop.m1.s06_software_aging.step2;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Cennik wynikający z umowy klienta - właściciel: zespół B2B. Reguła ryczałtu za dostawę trafiła tu
 * z kalkulatora dostawy (Move Function), bo zmienia się razem z umowami, a nie z cennikiem przewoźnika.
 */
final class CustomerPricingPolicy {
    static final BigDecimal B2B_FLAT_SHIPPING = new BigDecimal("9.99");

    /** Ryczałt za dostawę z umowy klienta; pusty, gdy klient płaci według cennika ogólnego. */
    Optional<BigDecimal> flatShipping(String customerId) {
        return customerId.startsWith("B2B") ? Optional.of(B2B_FLAT_SHIPPING) : Optional.empty();
    }
}
