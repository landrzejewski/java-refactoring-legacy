package pl.training.workshop.m4.s05_move.step4;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Krok 4: termin płatności przeniesiony do {@link PaymentAgreement} (Move Field). Faktura pamięta umowę,
 * na której ją wystawiono, a {@code paymentTermDays()} czyta termin z umowy.
 *
 * <p>Umowa jest niezmienna, a zmiana umowy klienta tworzy nowy obiekt. Faktury wystawione wcześniej
 * zachowują więc swój termin, tak jak przy kopiowaniu liczby. Odczyt przez {@code customer.agreement()}
 * zmieniłby znaczenie danych: nowa umowa przesunęłaby terminy starych faktur.
 */
public class Invoice {
    private final String number;
    private final Customer customer;
    private final LocalDate issuedAt;
    private final BigDecimal amount;
    private LocalDate paidAt;
    private final PaymentAgreement agreement;

    public Invoice(String number, Customer customer, LocalDate issuedAt, BigDecimal amount) {
        this.number = number;
        this.customer = customer;
        this.issuedAt = issuedAt;
        this.amount = amount;
        this.agreement = customer.agreement();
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
        return agreement.paymentTermDays();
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
