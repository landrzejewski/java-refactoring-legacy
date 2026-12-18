package pl.training.workshop.m4.s05_move.step1;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m4.s05_move.Mailer;

/**
 * Krok 1: {@code isOverdue} tylko deleguje do faktury. Jawna obsługa {@code null} zostaje tutaj: wywołanie
 * {@code invoice.isOverdue(today)} na {@code null} rzuciłoby NPE, a serwis zwracał {@code false}.
 */
public class PaymentReminderService {
    private final Mailer mailer;

    public PaymentReminderService(Mailer mailer) {
        this.mailer = mailer;
    }

    public boolean isOverdue(Invoice invoice, LocalDate today) {
        return invoice != null && invoice.isOverdue(today);
    }

    public void remindAll(List<Invoice> invoices, LocalDate today) {
        for (Invoice invoice : invoices) {
            if (isOverdue(invoice, today)) {
                mailer.send(invoice.customer().email(), "Przypomnienie: faktura " + invoice.number()
                        + " na " + invoice.amount() + " zł, termin minął "
                        + invoice.issuedAt().plusDays(invoice.paymentTermDays));
            }
        }
    }
}
