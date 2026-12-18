package pl.training.workshop.m3.s01a_dry.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Jedyny właściciel reguły stałego klienta: próg, stawka rabatu i zaokrąglenie. Zmiana progu z 10 na 8
 * zamówień albo rabatu z 5% na 7% to jedna linia w tej klasie.
 */
final class LoyaltyDiscount {
    private static final int REGULAR_FROM_ORDERS = 10;
    private static final BigDecimal RATE_AFTER_DISCOUNT = new BigDecimal("0.95");

    boolean isRegular(Customer customer) {
        return customer.ordersCount() >= REGULAR_FROM_ORDERS;
    }

    BigDecimal apply(Customer customer, BigDecimal total) {
        BigDecimal result = isRegular(customer) ? total.multiply(RATE_AFTER_DISCOUNT) : total;
        return result.setScale(2, RoundingMode.HALF_UP);
    }
}
