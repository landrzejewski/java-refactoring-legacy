package pl.training.workshop.m7.s01_break_dependencies.start;

import java.time.LocalDate;

import pl.training.workshop.m7.s01_break_dependencies.Invoice;
import pl.training.workshop.m7.s01_break_dependencies.ShopDatabase;

/**
 * Start: nocne zadanie wysyłające przypomnienia o fakturach po terminie - kod ze slajdu 7.1.
 *
 * <p>Wszystkie trzy zależności są ukryte w implementacji: klasa sama otwiera połączenie z bazą produkcyjną,
 * czyta zegar systemowy i woła statycznego {@code Mailer}. Sygnatura klasy nic o nich nie mówi.
 * Testu nie da się napisać - to dylemat Feathersa.
 */
public class PaymentReminder implements Runnable {
    static final String PRODUCTION_URL = "jdbc:postgresql://db.shop.example:5432/shop";

    /** Punkt wejścia produkcji (harmonogram zadań) - nie zmieniaj sygnatury. */
    public PaymentReminder() {
    }

    @Override
    public void run() {
        try (ShopDatabase db = new ShopDatabase(PRODUCTION_URL)) {     // klasa sama otwiera połączenie
            LocalDate today = LocalDate.now();                           // odczyt zegara systemowego
            for (Invoice invoice : db.overdueInvoices(today)) {
                Mailer.send(invoice.email(), text(invoice));             // wywołanie statyczne
            }
        }
    }

    private String text(Invoice invoice) {
        return "Faktura " + invoice.number() + " na kwotę " + invoice.amount().toPlainString()
                + " zł była płatna do " + invoice.dueDate() + ". Prosimy o wpłatę.";
    }
}
