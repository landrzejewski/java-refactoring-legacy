package pl.training.workshop.m4.s05_move.step3;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Krok 3: pole {@code paymentTermDays} schowane za metodą {@code paymentTermDays()} - pierwszy krok
 * przeniesienia pola. Wszystkie odczyty przechodzą teraz przez jedno miejsce, które w kroku 4 zmieni
 * źródło danych bez zmiany klientów.
 */
public class Invoice {
    private final String number;
    private final Customer customer;
    private final LocalDate issuedAt;
    private final BigDecimal amount;
    private LocalDate paidAt;
    private final int paymentTermDays;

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

    public int paymentTermDays() {
        return paymentTermDays;
    }

    public LocalDate paidAt() {
        return paidAt;
    }

    public void markPaid(LocalDate paidAt) {
        this.paidAt = paidAt;
    }

    /** Nieopłacona po upływie terminu. Dzień terminu jeszcze nie jest zaległością. */
    public boolean isOverdue(LocalDate today) {
        return paidAt == null && issuedAt.plusDays(paymentTermDays()).isBefore(today);
    }
}
