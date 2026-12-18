package pl.training.workshop.m7.s09_doublenegative.start;

import java.time.LocalDate;

/**
 * Start: voucher do strefy VIP z negatywnym predykatem isNotExpired().
 *
 * Co jest nie tak: w warunkach pojawia się !voucher.isNotExpired(today), które czytelnik
 * musi odwracać w głowie. Ważne: voucher jest ważny także w dniu validUntil (granica włącznie).
 * Każda pozytywna wersja tej reguły musi zachować tę granicę co do dnia.
 */
public record Voucher(String code, LocalDate validUntil) {
    public boolean isNotExpired(LocalDate today) {
        return !today.isAfter(validUntil);
    }
}
