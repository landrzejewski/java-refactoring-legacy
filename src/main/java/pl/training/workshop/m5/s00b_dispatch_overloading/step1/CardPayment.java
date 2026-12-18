package pl.training.workshop.m5.s00b_dispatch_overloading.step1;

import java.math.BigDecimal;

/** Płatność kartą. */
public class CardPayment extends Payment {
    public CardPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    @Override
    public String feeDescription() {
        return "prowizja kartowa 1,5%";
    }
}
