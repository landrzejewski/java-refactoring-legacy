package pl.training.workshop.m4.s05_move.step1;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Krok 1: {@code isOverdue} przeniesione z {@code PaymentReminderService} (F6, Move Method). Faktura ma
 * wszystkie potrzebne dane, więc to ona odpowiada na pytanie o zaległość (Information Expert).
 *
 * <p>Termin płatności jest nadal kopiowany z umowy klienta do publicznego pola. Nim zajmą się kroki 3 i 4.
 */
public class Invoice {
    private final String number;
    private final Customer customer;
    private final LocalDate issuedAt;
    private final BigDecimal amount;
    private LocalDate paidAt;
    public int paymentTermDays;

    public Invoice(String number, Customer customer, LocalDate issuedAt, BigDecimal amount) {
        this.number = number;
        this.customer = customer;
        this.issuedAt = issuedAt;
        this.amount = amount;
        this.paymentTermDays = customer.agreement().paymentTermDays();
    }

    public String number() {
        return number;
    }

    public Customer customer() {
        return customer;
    }

    public LocalDate issuedAt() {
        return issuedAt;
    }

    public BigDecimal amount() {
        return amount;
    }

    public LocalDate paidAt() {
        return paidAt;
    }

    public void markPaid(LocalDate paidAt) {
        this.paidAt = paidAt;
    }

    /** Nieopłacona po upływie terminu. Dzień terminu jeszcze nie jest zaległością. */
    public boolean isOverdue(LocalDate today) {
        return paidAt == null && issuedAt.plusDays(paymentTermDays).isBefore(today);
    }
}
