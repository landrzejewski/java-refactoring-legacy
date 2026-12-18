package pl.training.workshop.m5.s00b_dispatch_overloading.start;

import java.math.BigDecimal;

/** Płatność kartą. */
public class CardPayment extends Payment {
    public CardPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    public String feeDescription() {
        return "prowizja kartowa 1,5%";
    }
}
