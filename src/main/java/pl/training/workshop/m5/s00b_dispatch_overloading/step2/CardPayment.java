package pl.training.workshop.m5.s00b_dispatch_overloading.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Płatność kartą. */
public class CardPayment extends Payment {
    private static final BigDecimal CARD_RATE = new BigDecimal("0.015");

    public CardPayment(String id, BigDecimal amount) {
        super(id, amount);
    }

    @Override
    public String feeDescription() {
        return "prowizja kartowa 1,5%";
    }

    @Override
    public BigDecimal fee() {
        return amount().multiply(CARD_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
