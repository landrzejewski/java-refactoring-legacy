package pl.training.workshop.m7.s09_doublenegative.step2;

import java.time.LocalDate;

/**
 * Voucher z pozytywnym predykatem isExpired() obok starego isNotExpired() (krok 1; w kroku 2 bez zmian).
 *
 * isExpired() jest zdefiniowane przez zaprzeczenie starej metody, więc granica (ważny
 * w dniu validUntil) zgadza się z definicji. Nie przepisujemy jeszcze reguły na nowo,
 * żeby nie pomylić się o jeden dzień (np. !today.isBefore(validUntil) byłoby błędem).
 */
public record Voucher(String code, LocalDate validUntil) {
    public boolean isNotExpired(LocalDate today) {
        return !today.isAfter(validUntil);
    }

    public boolean isExpired(LocalDate today) {
        return !isNotExpired(today);
    }
}
