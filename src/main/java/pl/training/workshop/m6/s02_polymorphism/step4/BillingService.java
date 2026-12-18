package pl.training.workshop.m6.s02_polymorphism.step4;

import java.math.BigDecimal;

/** Rozliczenia abonamentu. */
public class BillingService {
    public BigDecimal monthlyFee(Membership membership) {
        return membership.monthlyFee();
    }
}
