package pl.training.workshop.m6.s02_polymorphism.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Członkostwo podstawowe. */
record Basic(String customerId) implements Membership {
    @Override
    public MembershipType type() {
        return MembershipType.BASIC;
    }

    @Override
    public BigDecimal monthlyFee() {
        return new BigDecimal("0.00");
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("200.00");
    }
}
