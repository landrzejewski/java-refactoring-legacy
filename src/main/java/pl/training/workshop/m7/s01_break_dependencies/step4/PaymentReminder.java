package pl.training.workshop.m7.s01_break_dependencies.step4;

import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_break_dependencies.Invoice;
import pl.training.workshop.m7.s01_break_dependencies.ShopDatabase;

/**
 * Krok 4: tymczasowe metody chronione usunięte (Inline Method) - zostały tylko zależności z konstruktora.
 *
 * <p>Test nie zna już wnętrza klasy: rozmawia z nią przez konstruktor i {@code run()}. Zależności są jawne
 * w sygnaturze, a decyzja o implementacji zapada tam, gdzie obiekt jest tworzony (punkt aktywacji).
 */
public class PaymentReminder implements Runnable {
    static final String PRODUCTION_URL = "jdbc:postgresql://db.shop.example:5432/shop";

    private final Supplier<ShopDatabase> databases;
    private final Clock clock;
    private final MailSender mail;

    /** Punkt wejścia produkcji (harmonogram zadań) - nie zmieniaj sygnatury. */
    public PaymentReminder() {
        this(() -> new ShopDatabase(PRODUCTION_URL), Clock.systemDefaultZone(), Mailer::send);
    }

    /**
     * Konstruktor ze szwami. Publiczny tylko dlatego, że testy warsztatu leżą w pakiecie sceny, a nie wariantu.
     * W projekcie test leżałby w tym samym pakiecie i wystarczyłaby widoczność pakietowa, jak na slajdzie.
     */
    public PaymentReminder(Supplier<ShopDatabase> databases, Clock clock, MailSender mail) {
        this.databases = databases;
        this.clock = clock;
        this.mail = mail;
    }

    @Override
    public void run() {
        try (ShopDatabase db = databases.get()) {          // nowe połączenie na każdy przebieg, jak w start
            LocalDate today = LocalDate.now(clock);
            for (Invoice invoice : db.overdueInvoices(today)) {
                mail.send(invoice.email(), text(invoice));
            }
        }
    }

    private String text(Invoice invoice) {
        return "Faktura " + invoice.number() + " na kwotę " + invoice.amount().toPlainString()
                + " zł była płatna do " + invoice.dueDate() + ". Prosimy o wpłatę.";
    }
}
