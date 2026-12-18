package pl.training.workshop.m7.s09_doublenegative.start;

import java.time.LocalDate;

/**
 * Start: decyzja o wejściu do strefy VIP i plakietka klienta.
 *
 * Co jest nie tak: warunki !customer.notVip() i !voucher.isNotExpired(today) to podwójne
 * zaprzeczenia. Każde wymaga od czytelnika dwóch operacji logicznych, a w przeglądzie kodu
 * łatwo przeoczyć, że jeden wykrzyknik za dużo odwraca decyzję.
 *
 * Reguła, której nie wolno zmienić: VIP wchodzi zawsze, zwykły klient tylko z ważnym
 * voucherem (ważnym także w ostatnim dniu), brak vouchera oznacza odmowę.
 */
public final class LoungeAccess {
    public boolean canEnter(Customer customer, Voucher voucher, LocalDate today) {
        if (!customer.notVip()) {
            return true;
        }
        if (voucher == null) {
            return false;
        }
        if (!voucher.isNotExpired(today)) {
            return false;
        }
        return true;
    }

    public String badge(Customer customer) {
        return !customer.notVip() ? "VIP" : "STANDARD";
    }
}
