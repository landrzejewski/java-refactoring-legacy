package pl.training.workshop.m3.s05_away_from_pattern.step2;

import java.math.BigDecimal;

/** Strategia płatności. Kiedyś były trzy (karta, przelew, raty); przelew i raty wycofano dwa lata temu. */
interface PaymentStrategy {
    String pay(String orderId, BigDecimal amount);
}
