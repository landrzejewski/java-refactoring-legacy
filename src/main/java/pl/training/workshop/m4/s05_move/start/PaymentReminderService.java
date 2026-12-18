package pl.training.workshop.m4.s05_move.start;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m4.s05_move.Mailer;

/**
 * Start: {@code isOverdue} korzysta wyłącznie z danych faktury (Feature Envy, slajd 4.5).
 * {@code remindAll} koordynuje fakturę, klienta i pocztę.
 */
public class PaymentReminderService {
    private final Mailer mailer;

    public PaymentReminderService(Mailer mailer) {
        this.mailer = mailer;
    }

    public boolean isOverdue(Invoice invoice, LocalDate today) {
        if (invoice == null) {
            return false;
        }
        return invoice.paidAt() == null
                && invoice.issuedAt().plusDays(invoice.paymentTermDays).isBefore(today);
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
