package pl.training.workshop.m6.s02_polymorphism.step4;

import java.math.BigDecimal;

/** Członkostwo podstawowe. */
record Basic(String customerId) implements Membership {
    @Override
    public BigDecimal monthlyFee() {
        return new BigDecimal("0.00");
    }

    @Override
    public BigDecimal freeShippingThreshold() {
        return new BigDecimal("200.00");
    }

    @Override
    public int pointsMultiplier() {
        return 1;
    }
}
