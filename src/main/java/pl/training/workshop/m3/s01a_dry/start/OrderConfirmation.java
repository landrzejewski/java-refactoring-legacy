package pl.training.workshop.m3.s01a_dry.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Moduł zamówień. Reguła stałego klienta, postać pierwsza: próg >= 10 i mnożnik 0.95. */
class OrderConfirmation {

    BigDecimal total(Customer customer, BigDecimal cartTotal) {
        BigDecimal total = cartTotal;
        if (customer.ordersCount() >= 10) total = total.multiply(new BigDecimal("0.95"));
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
