package pl.training.workshop.m6.s02_polymorphism.step1;

import java.math.BigDecimal;

/** Rozliczenia abonamentu. */
public class BillingService {
    private static final BigDecimal PLUS_FEE = new BigDecimal("19.99");
    private static final BigDecimal USER_FEE = new BigDecimal("12.00");

    public BigDecimal monthlyFee(Membership membership) {
        return switch (membership.type()) {
            case BASIC -> new BigDecimal("0.00");
            case PLUS -> PLUS_FEE;
            // rzutowanie tymczasowe: zniknie, gdy reguła trafi do rekordu Business
            case BUSINESS -> USER_FEE.multiply(BigDecimal.valueOf(((Business) membership).users()));
        };
    }
}
