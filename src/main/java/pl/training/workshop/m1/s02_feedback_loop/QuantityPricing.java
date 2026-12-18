package pl.training.workshop.m1.s02_feedback_loop;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: wartość jednej linii zamówienia po rabacie ilościowym. W start i step1 nie ma
 * publicznego miejsca, które to liczy - reguła jest zakopana w {@code process()}.
 */
@FunctionalInterface
public interface QuantityPricing {
    BigDecimal lineTotal(int qty, BigDecimal unitPrice);
}
