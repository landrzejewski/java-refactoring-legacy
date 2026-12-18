package pl.training.workshop.m7.s01_break_dependencies.step3;

import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_break_dependencies.Invoice;
import pl.training.workshop.m7.s01_break_dependencies.ShopDatabase;

/**
 * Krok 3: parametryzacja konstruktora (Parameterize Constructor) - punkt aktywacji szwów jest teraz na zewnątrz.
 *
 * <p>Konstruktor bez parametrów zachowuje zachowanie produkcyjne, więc harmonogram zadań nie wymaga zmian.
 * Baza przychodzi jako fabryka {@code Supplier<ShopDatabase>}, a nie gotowe połączenie: klasa otwierała
 * połączenie przy każdym {@code run()} i zamykała je po przebiegu - ten czas życia zostaje.
 * Metody chronione z kroku 1 jeszcze istnieją, ale korzystają już z pól.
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
        try (ShopDatabase db = openDatabase()) {
            LocalDate today = today();
            for (Invoice invoice : db.overdueInvoices(today)) {
                send(invoice.email(), text(invoice));
            }
        }
    }

    // TYMCZASOWE szwy z kroku 1 - korzystają już z pól, znikną w kroku 4
    protected ShopDatabase openDatabase() {
        return databases.get();
    }

    protected LocalDate today() {
        return LocalDate.now(clock);
    }

    protected void send(String to, String text) {
        mail.send(to, text);
    }

    private String text(Invoice invoice) {
        return "Faktura " + invoice.number() + " na kwotę " + invoice.amount().toPlainString()
                + " zł była płatna do " + invoice.dueDate() + ". Prosimy o wpłatę.";
    }
}
