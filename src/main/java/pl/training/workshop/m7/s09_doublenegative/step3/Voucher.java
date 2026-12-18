package pl.training.workshop.m7.s09_doublenegative.step3;

import java.time.LocalDate;

/**
 * Krok 3: isExpired() jest jedyną definicją reguły ważności; isNotExpired() usunięte (Safe Delete).
 *
 * Implementacja to dokładne zaprzeczenie dawnej: today.isAfter(validUntil).
 * Voucher nadal jest ważny w dniu validUntil.
 */
public record Voucher(String code, LocalDate validUntil) {
    public boolean isExpired(LocalDate today) {
        return today.isAfter(validUntil);
    }
}
