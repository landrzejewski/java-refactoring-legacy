package pl.training.workshop.m3.s01c_yagni.step2;

import java.math.BigDecimal;

/** Krok 2: z interfejsu wtyczki zostało tylko to, czego używa kasa. Nadal ma jedną implementację. */
interface PaymentPlugin {
    String pay(String orderId, BigDecimal amount);
}
