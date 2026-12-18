package pl.training.exercises.m2.ex03_invoice_due_date.start;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

import pl.training.exercises.m2.ex03_invoice_due_date.Invoice;
import pl.training.exercises.m2.ex03_invoice_due_date.Invoicing;

/**
 * Start: wystawianie faktur. Termin płatności liczy prywatne {@code dueDate} (miejsce zmiany): 14 dni dla
 * klienta indywidualnego, 30 dla firmy, a termin wypadający w weekend przesuwa się na poniedziałek.
 * Księgowość zapowiedziała zmianę: termin ma omijać także święta.
 */
public class InvoiceIssuer implements Invoicing {
    private final Clock clock;
    private int seq;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceIssuer(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Invoice issue(String orderId, BigDecimal amount, boolean businessCustomer) {
        LocalDate today = LocalDate.now(clock);
        seq++;
        return new Invoice("FV/" + today.getYear() + "/" + seq, orderId, amount, today,
                dueDate(today, businessCustomer));
    }

    private LocalDate dueDate(LocalDate issued, boolean b) {
        LocalDate d = issued.plusDays(b ? 30 : 14);
        if (d.getDayOfWeek() == DayOfWeek.SATURDAY) {
            d = d.plusDays(2);
        } else if (d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d;
    }
}
