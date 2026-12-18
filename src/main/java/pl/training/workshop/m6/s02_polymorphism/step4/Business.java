package pl.training.workshop.m6.s02_polymorphism.step4;

import java.math.BigDecimal;

/** Członkostwo firmowe: jedyny rodzaj, dla którego liczba użytkowników ma znaczenie. */
record Business(String customerId, int users) implements Membership {
    private static final BigDecimal USER_FEE = new BigDecimal("12.00");

    @Override
    public BigDecimal monthlyFee() {
        return USER_FEE.multiply(BigDecimal.valueOf(users));
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("100.00");
    }

    @Override
    public int pointsMultiplier() {
        return 3;
    }
}
