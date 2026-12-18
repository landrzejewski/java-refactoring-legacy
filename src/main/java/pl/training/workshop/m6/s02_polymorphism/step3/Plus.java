package pl.training.workshop.m6.s02_polymorphism.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Członkostwo Plus. */
record Plus(String customerId) implements Membership {
    private static final BigDecimal FEE = new BigDecimal("19.99");

    @Override
    public MembershipType type() {
        return MembershipType.PLUS;
    }

    @Override
    public BigDecimal monthlyFee() {
        return FEE;
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("0.00");
    }
}
