package pl.training.workshop.m6.s02_polymorphism.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Członkostwo firmowe: jedyny rodzaj, dla którego liczba użytkowników ma znaczenie. */
record Business(String customerId, int users) implements Membership {
    private static final BigDecimal USER_FEE = new BigDecimal("12.00");

    @Override
    public MembershipType type() {
        return MembershipType.BUSINESS;
    }

    @Override
    public BigDecimal monthlyFee() {
        return USER_FEE.multiply(BigDecimal.valueOf(users));
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("100.00");
    }
}
