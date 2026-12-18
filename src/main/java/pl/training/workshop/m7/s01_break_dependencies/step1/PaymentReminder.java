package pl.training.workshop.m7.s01_break_dependencies.step1;

import java.time.LocalDate;

import pl.training.workshop.m7.s01_break_dependencies.Invoice;
import pl.training.workshop.m7.s01_break_dependencies.ShopDatabase;

/**
 * Krok 1: podklasa z nadpisaną metodą (Subclass and Override Method) - pierwszy, najmniejszy szew.
 *
 * <p>Trzy wyrażenia z {@code run()} trafiły do metod chronionych (Extract Method w IDE, bez testów).
 * Produkcja działa jak dotąd, a test tworzy podklasę, która je nadpisuje. To rozwiązanie tymczasowe:
 * wiąże test z wnętrzem klasy i wymaga, żeby ani klasa, ani metody nie były {@code final} ani prywatne.
 */
public class PaymentReminder implements Runnable {
    static final String PRODUCTION_URL = "jdbc:postgresql://db.shop.example:5432/shop";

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
        Mailer.send(to, text);
    }

    private String text(Invoice invoice) {
        return "Faktura " + invoice.number() + " na kwotę " + invoice.amount().toPlainString()
                + " zł była płatna do " + invoice.dueDate() + ". Prosimy o wpłatę.";
    }
}
