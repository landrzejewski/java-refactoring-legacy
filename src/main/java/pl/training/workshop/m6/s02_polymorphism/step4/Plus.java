package pl.training.workshop.m6.s02_polymorphism.step4;

import java.math.BigDecimal;

/** Członkostwo Plus. */
record Plus(String customerId) implements Membership {
    private static final BigDecimal FEE = new BigDecimal("19.99");

    @Override
    public BigDecimal monthlyFee() {
        return FEE;
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("0.00");
    }

    @Override
    public int pointsMultiplier() {
        return 2;
    }
}
