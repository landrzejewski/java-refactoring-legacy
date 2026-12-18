package pl.training.workshop.m4.s05_move.step4;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m4.s05_move.Mailer;

/**
 * Krok 2: klienci wołają {@code invoice.isOverdue(today)} bezpośrednio, a delegująca metoda serwisu
 * zniknęła. Każdy klient sam pilnuje {@code null} tam, gdzie faktura może nie istnieć.
 *
 * <p>{@code remindAll} zostaje w serwisie: koordynuje fakturę, klienta i pocztę, więc nie należy do żadnej
 * z tych klas (slajd „Ograniczenia przeniesienia metody”).
 */
public class PaymentReminderService {
    private final Mailer mailer;

    public PaymentReminderService(Mailer mailer) {
        this.mailer = mailer;
    }

    public void remindAll(List<Invoice> invoices, LocalDate today) {
        for (Invoice invoice : invoices) {
            if (invoice != null && invoice.isOverdue(today)) {
                mailer.send(invoice.customer().email(), "Przypomnienie: faktura " + invoice.number()
                        + " na " + invoice.amount() + " zł, termin minął "
                        + invoice.issuedAt().plusDays(invoice.paymentTermDays()));
            }
        }
    }
}
