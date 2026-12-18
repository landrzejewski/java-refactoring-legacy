package pl.training.workshop.m8.s03_preparatory.step3;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;

import pl.training.workshop.m8.s03_preparatory.Cart;

/**
 * Reguły rabatów. Commit 3 dodał regułę Black Friday (-10% po kuponie, przed rabatem kwotowym) - to zmiana
 * zachowania z własnymi testami. Zaokrągla dopiero wywołujący.
 */
final class DiscountRules {
    private static final BigDecimal WELCOME_COUPON = new BigDecimal("0.90");
    private static final BigDecimal BIG_CART_FROM = new BigDecimal("300.00");
    private static final BigDecimal BIG_CART_DISCOUNT = new BigDecimal("20.00");
    private static final BigDecimal BLACK_FRIDAY = new BigDecimal("0.90");

    private DiscountRules() {
    }

    static BigDecimal apply(Cart cart, BigDecimal subtotal, LocalDate orderDate) {
        BigDecimal total = subtotal;
        if ("WELCOME10".equals(cart.coupon())) {
            total = total.multiply(WELCOME_COUPON);
        }
        if (isBlackFriday(orderDate)) {
            total = total.multiply(BLACK_FRIDAY);
        }
        if (subtotal.compareTo(BIG_CART_FROM) >= 0) {
            total = total.subtract(BIG_CART_DISCOUNT);
        }
        return total;
    }

    /**
     * Black Friday: dzień po amerykańskim Święcie Dziękczynienia, czyli po czwartym czwartku listopada.
     * To nie zawsze czwarty piątek: gdy 1 listopada wypada w piątek (np. 2024), jest to piąty piątek.
     */
    private static boolean isBlackFriday(LocalDate date) {
        return date.getMonth() == Month.NOVEMBER
                && date.equals(date.with(TemporalAdjusters.dayOfWeekInMonth(4, DayOfWeek.THURSDAY)).plusDays(1));
    }
}
