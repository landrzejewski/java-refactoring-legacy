package pl.training.workshop.m6.s02_polymorphism.start;

import java.math.BigDecimal;

/** Reguły dostawy. */
public class ShippingService {
    public BigDecimal freeShippingThreshold(Membership membership) {
        return switch (membership.getType()) {
            case BASIC -> new BigDecimal("200.00");
            case PLUS -> new BigDecimal("0.00");
            case BUSINESS -> new BigDecimal("100.00");
        };
    }
}
