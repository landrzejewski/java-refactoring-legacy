package pl.training.workshop.m7.s09_doublenegative.step2;

import java.time.LocalDate;

/**
 * Wstęp do strefy VIP po migracji użyć (krok 2; w kroku 3 bez zmian).
 *
 * Krok 2: każde !negatyw() zastąpiliśmy pozytywnym predykatem: !customer.notVip() stało się
 * customer.vip(), a !voucher.isNotExpired(today) stało się voucher.isExpired(today).
 * Warunki czyta się teraz wprost, bez odwracania w głowie. Kolejność warunków i wyniki bez zmian.
 */
public final class LoungeAccess {
    public boolean canEnter(Customer customer, Voucher voucher, LocalDate today) {
        if (customer.vip()) {
            return true;
        }
        if (voucher == null) {
            return false;
        }
        if (voucher.isExpired(today)) {
            return false;
        }
        return true;
    }

    public String badge(Customer customer) {
        return customer.vip() ? "VIP" : "STANDARD";
    }
}
