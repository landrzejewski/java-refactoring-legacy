package pl.training.workshop.m7.s09_double_negative.step2;

import java.time.LocalDate;

/**
 * Reguły użycia kuponu. Od kroku 2: wywołania przełączone na {@code isExpired}. Wywołanie z {@code !} stało się
 * wywołaniem bez zaprzeczenia, a wywołanie bez {@code !} dostało jedno, widoczne w miejscu użycia.
 */
public class CouponEligibility {

    /** Czy klient może użyć kuponu w kasie. */
    public boolean canUse(Customer customer, Coupon coupon, LocalDate today) {
        if (!customer.isNotActive() && !coupon.isExpired(today)) {
            return customer.notBlocked() == null || customer.notBlocked();
        }
        return false;
    }

    /** Czy wysłać aktywnemu klientowi wiadomość „Twój kupon wygasł” (przykład ze slajdu 7.9). */
    public boolean shouldSendExpiryNotice(Customer customer, Coupon coupon, LocalDate today) {
        return !customer.isNotActive() && coupon.isExpired(today);
    }
}
