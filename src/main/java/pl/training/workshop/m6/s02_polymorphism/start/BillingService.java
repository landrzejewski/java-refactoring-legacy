package pl.training.workshop.m6.s02_polymorphism.start;

import java.math.BigDecimal;

/** Rozliczenia abonamentu. */
public class BillingService {
    private static final BigDecimal PLUS_FEE = new BigDecimal("19.99");
    private static final BigDecimal USER_FEE = new BigDecimal("12.00");

    public BigDecimal monthlyFee(Membership membership) {
        return switch (membership.getType()) {
            case BASIC -> new BigDecimal("0.00");
            case PLUS -> PLUS_FEE;
            case BUSINESS -> USER_FEE.multiply(BigDecimal.valueOf(membership.getUsers()));
        };
    }
}
