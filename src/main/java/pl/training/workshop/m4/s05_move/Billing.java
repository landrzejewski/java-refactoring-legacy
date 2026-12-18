package pl.training.workshop.m4.s05_move;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrakt sceny: moduł rozliczeń widziany z zewnątrz. Testy rozmawiają przez niego z każdym wariantem,
 * posługując się numerami faktur i identyfikatorami klientów. Nie zmieniaj go.
 */
public interface Billing {
    void addCustomer(String customerId, String email, int paymentTermDays);

    /** Nowa umowa z klientem. Dotyczy faktur wystawionych od teraz. */
    void changePaymentTerm(String customerId, int paymentTermDays);

    void issueInvoice(String number, String customerId, LocalDate issuedAt, BigDecimal amount);

    void markPaid(String number, LocalDate paidAt);

    /** Nieznany numer faktury: {@code false}. */
    boolean isOverdue(String number, LocalDate today);

    /** Przypomnienia dla zaległych faktur z listy. Nieznane numery są pomijane. */
    void remindAll(List<String> numbers, LocalDate today);
}
