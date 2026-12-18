package pl.training.workshop.m7.s03_break_responsibilities.step3;

import pl.training.workshop.m7.s03_break_responsibilities.Mailer;
import pl.training.workshop.m7.s03_break_responsibilities.OrderRequest;

/**
 * Treść wiadomości po złożeniu zamówienia. Aktor: dział marketingu. Dostaje gotową {@link Price} - nie liczy
 * sumy ani rabatu po swojemu, więc wiadomość zawsze pokazuje tę samą kwotę co potwierdzenie.
 */
class OrderNotifier {
    private final Mailer mailer;

    OrderNotifier(Mailer mailer) {
        this.mailer = mailer;
    }

    void orderPlaced(OrderRequest request, Price price) {
        String body = "Dziękujemy za zamówienie! Do zapłaty: " + price.total() + " zł.";
        if (price.discount().signum() > 0) {
            body += " Oszczędzasz " + price.discount() + " zł z kodem WIOSNA10.";
        }
        mailer.send(request.customerEmail(), "Potwierdzenie zamówienia", body);
    }
}
