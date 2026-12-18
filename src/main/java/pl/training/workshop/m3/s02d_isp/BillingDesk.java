package pl.training.workshop.m3.s02d_isp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Kontrakt sceny: trzech klientów faktur widzianych z zewnątrz - obsługa zamówień, windykacja i raport
 * miesięczny. Nie zmieniaj.
 */
public interface BillingDesk extends Reminders {
    /** Obsługa zamówień: wystawia fakturę. */
    Invoice fulfil(Order order);

    /** Obsługa zamówień: koryguje kwotę faktury. */
    void correct(InvoiceId id, Correction correction);

    /** Zaksięgowanie wpłaty (import wyciągu). */
    void markPaid(InvoiceId id);

    /** Raport miesięczny: suma kwot faktur wystawionych w miesiącu. */
    BigDecimal revenue(YearMonth month);

    /** Windykacja: przypomnienia dla nieopłaconych faktur, których termin minął PRZED {@code today}. */
    @Override
    List<String> reminders(LocalDate today);
}
