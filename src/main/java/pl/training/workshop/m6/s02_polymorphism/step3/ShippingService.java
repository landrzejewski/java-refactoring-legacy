package pl.training.workshop.m6.s02_polymorphism.step3;

import java.math.BigDecimal;

/** Reguły dostawy. */
public class ShippingService {
    public BigDecimal freeShippingThreshold(Membership membership) {
        return membership.freeShippingThreshold();
    }
}
