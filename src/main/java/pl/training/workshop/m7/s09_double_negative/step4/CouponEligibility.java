package pl.training.workshop.m7.s09_double_negative.step4;

import java.time.LocalDate;

/**
 * Reguły użycia kuponu. Krok 4: obie nazwy są twierdzące, zaprzeczenie zostało tylko tam, gdzie wynika z reguły:
 * {@code customer.isActive() && !coupon.isExpired(today)}.
 */
public class CouponEligibility {

    /** Czy klient może użyć kuponu w kasie. */
    public boolean canUse(Customer customer, Coupon coupon, LocalDate today) {
        if (customer.isActive() && !coupon.isExpired(today)) {
            return customer.notBlocked() == null || customer.notBlocked();
        }
        return false;
    }

    /** Czy wysłać aktywnemu klientowi wiadomość „Twój kupon wygasł” (przykład ze slajdu 7.9). */
    public boolean shouldSendExpiryNotice(Customer customer, Coupon coupon, LocalDate today) {
        return customer.isActive() && coupon.isExpired(today);
    }
}
