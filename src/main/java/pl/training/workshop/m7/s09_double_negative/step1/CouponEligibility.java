package pl.training.workshop.m7.s09_double_negative.step1;

import java.time.LocalDate;

/** Reguły użycia kuponu. Start: łańcuchy {@code !} na nazwach, które same są przeczące. */
public class CouponEligibility {

    /** Czy klient może użyć kuponu w kasie. */
    public boolean canUse(Customer customer, Coupon coupon, LocalDate today) {
        if (!customer.isNotActive() && coupon.isNotExpired(today)) {
            return customer.notBlocked() == null || customer.notBlocked();
        }
        return false;
    }

    /** Czy wysłać aktywnemu klientowi wiadomość „Twój kupon wygasł” (przykład ze slajdu 7.9). */
    public boolean shouldSendExpiryNotice(Customer customer, Coupon coupon, LocalDate today) {
        return !customer.isNotActive() && !coupon.isNotExpired(today);
    }
}
