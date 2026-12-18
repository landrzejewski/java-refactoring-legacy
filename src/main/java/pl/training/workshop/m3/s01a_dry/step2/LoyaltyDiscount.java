package pl.training.workshop.m3.s01a_dry.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Właściciel reguły stałego klienta (slajd 3.1 „Powtórzenie wiedzy w różnej postaci”). Wydzielony z
 * {@code OrderConfirmation} bez zmiany postaci: próg, mnożnik i zaokrąglenie po odjęciu rabatu.
 */
final class LoyaltyDiscount {
    private static final BigDecimal RATE_AFTER_DISCOUNT = new BigDecimal("0.95");

    BigDecimal apply(Customer customer, BigDecimal total) {
        BigDecimal result = total;
        if (customer.ordersCount() >= 10) result = result.multiply(RATE_AFTER_DISCOUNT);
        return result.setScale(2, RoundingMode.HALF_UP);
    }
}
