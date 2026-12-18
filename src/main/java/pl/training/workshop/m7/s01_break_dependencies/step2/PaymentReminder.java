package pl.training.workshop.m7.s01_break_dependencies.step2;

import java.time.LocalDate;

import pl.training.workshop.m7.s01_break_dependencies.Invoice;
import pl.training.workshop.m7.s01_break_dependencies.ShopDatabase;

/**
 * Krok 2: wyodrębniony interfejs {@link MailSender} i delegat instancyjny dla statycznego {@code Mailer}.
 *
 * <p>W Javie referencja {@code Mailer::send} jest gotowym delegatem instancyjnym (Introduce Instance
 * Delegator): obiekt implementujący {@code MailSender}, który przekazuje wywołanie do metody statycznej.
 * Wywołanie {@code mail.send(...)} na obiekcie jest już szwem obiektowym. Test nadal działa przez podklasę -
 * punkt aktywacji (konstruktor) powstanie w kroku 3.
 */
public class PaymentReminder implements Runnable {
    static final String PRODUCTION_URL = "jdbc:postgresql://db.shop.example:5432/shop";

    private final MailSender mail = Mailer::send; // delegat instancyjny dla wywołania statycznego

    /** Punkt wejścia produkcji (harmonogram zadań) - nie zmieniaj sygnatury. */
    public PaymentReminder() {
    }

    @Override
    public void run() {
        try (ShopDatabase db = openDatabase()) {
            LocalDate today = today();
            for (Invoice invoice : db.overdueInvoices(today)) {
                send(invoice.email(), text(invoice));
            }
        }
    }

    // TYMCZASOWE szwy dla testu (Subclass and Override) - znikną w kroku 4
    protected ShopDatabase openDatabase() {
        return new ShopDatabase(PRODUCTION_URL);
    }

    protected LocalDate today() {
        return LocalDate.now();
    }

    protected void send(String to, String text) {
        mail.send(to, text);
    }

    private String text(Invoice invoice) {
        return "Faktura " + invoice.number() + " na kwotę " + invoice.amount().toPlainString()
                + " zł była płatna do " + invoice.dueDate() + ". Prosimy o wpłatę.";
    }
}
