package pl.training.workshop.m4.s05_move.start;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Faktura. Termin płatności jest kopiowany z umowy klienta przy wystawieniu i trzymany w publicznym polu,
 * choć wynika z umowy, a nie z faktury.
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
}
