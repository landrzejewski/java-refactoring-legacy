package pl.training.workshop.m7.s01_break_dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Kontrakt przypomnień o płatnościach. Test zachowania wymaga trzech szwów: bazy, zegara i poczty.
 * Start ich nie ma (dylemat Feathersa), więc dla start hook fabryki zwraca {@code null}, a testy zachowania
 * są pomijane z opisem powodu. Zawsze przechodzi tylko test produkcyjnego konstruktora - on obowiązuje
 * wszystkie warianty, bo konstruktor bezargumentowy ma zachować zachowanie produkcyjne.
 */
abstract class PaymentReminderContractTest {
    /** Stały zegar: 14 marca 2026, 10:15 czasu warszawskiego. */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-14T09:15:00Z"), ZoneId.of("Europe/Warsaw"));

    private final EventLog log = new EventLog();
    private final List<ShopDatabase> opened = new ArrayList<>();

    /** Hook wariantu: przypomnienie z konstruktora produkcyjnego (bez parametrów). */
    protected abstract Runnable productionReminder();

    /**
     * Hook wariantu: przypomnienie z podstawionymi zależnościami albo {@code null}, gdy wariant nie ma szwów.
     * Kroki 1-2 tworzą podklasę testową, kroki 3-4 korzystają z konstruktora.
     */
    protected abstract Runnable newReminder(Supplier<ShopDatabase> databases, Clock clock, BiConsumer<String, String> mail);

    /** Wspólny sprawdzian dla kroków 2-4: wyodrębniony interfejs ma tylko metody, których używa klasa (ISP). */
    protected static void assertSingleMethodInterface(Class<?> type) {
        assertTrue(type.isInterface(), type + " powinien być interfejsem");
        List<String> methods = Arrays.stream(type.getDeclaredMethods()).map(Method::getName).toList();
        assertEquals(List.of("send"), methods);
    }

    private Runnable reminderWith(Clock clock, Invoice... invoices) {
        Supplier<ShopDatabase> databases = () -> {
            var db = new ShopDatabase("mem:shop-test");
            Arrays.stream(invoices).forEach(db::insert);
            opened.add(db);
            return db;
        };
        Runnable reminder = newReminder(databases, clock, (to, text) -> log.record(to + " | " + text));
        assumeTrue(reminder != null, "start nie ma szwu – dylemat Feathersa: żeby zmienić kod, potrzebny jest test,"
                + " a żeby napisać test, trzeba zmienić kod");
        return reminder;
    }

    private Runnable reminder(Invoice... invoices) {
        return reminderWith(CLOCK, invoices);
    }

    private static Invoice invoice(String number, String email, String amount, String dueDate) {
        return new Invoice(number, email, new BigDecimal(amount), LocalDate.parse(dueDate));
    }

    @Test
    @DisplayName("konstruktor bez parametrów zachowuje produkcję: bez sieci produkcyjnej run() pada")
    void productionConstructorStillNeedsProduction() {
        var error = assertThrows(IllegalStateException.class, () -> productionReminder().run());
        assertTrue(error.getMessage().startsWith("cannot connect to jdbc:postgresql://db.shop.example"),
                error.getMessage());
    }

    /** Łapie: pomylenie granicy (termin dziś to jeszcze nie zaległość) i pozostawienie {@code LocalDate.now()}. */
    @Test
    @DisplayName("przypomnienie tylko dla faktury PO terminie - termin dziś i jutro bez przypomnienia")
    void remindsOnlyOverdueInvoices() {
        reminder(invoice("FV/2026/0001", "anna@example.com", "89.00", "2026-03-13"),
                invoice("FV/2026/0002", "bartek@example.com", "1299.99", "2026-03-14"),
                invoice("FV/2026/0003", "biuro@firma.example", "218.90", "2026-03-15")).run();
        assertEquals(List.of("anna@example.com | Faktura FV/2026/0001 na kwotę 89.00 zł była płatna do 2026-03-13."
                + " Prosimy o wpłatę."), log.events());
    }

    @Test
    @DisplayName("jeden mail na fakturę, z dokładną treścią i w kolejności z bazy")
    void oneMailPerOverdueInvoice() {
        reminder(invoice("FV/2026/0001", "anna@example.com", "89.00", "2026-02-28"),
                invoice("FV/2026/0004", "anna@example.com", "24.50", "2026-03-01")).run();
        assertEquals(List.of(
                "anna@example.com | Faktura FV/2026/0001 na kwotę 89.00 zł była płatna do 2026-02-28. Prosimy o wpłatę.",
                "anna@example.com | Faktura FV/2026/0004 na kwotę 24.50 zł była płatna do 2026-03-01. Prosimy o wpłatę."),
                log.events());
    }

    /** Łapie: zegar systemowy zamiast wstrzykniętego (wynik zależałby od dnia uruchomienia testu). */
    @Test
    @DisplayName("dzień bierze się z podanego zegara, nie z systemowego")
    void todayComesFromTheClock() {
        Clock newYear2026 = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneId.of("Europe/Warsaw"));
        reminderWith(newYear2026, invoice("FV/2026/0001", "anna@example.com", "89.00", "2026-03-13")).run();
        assertEquals(List.of(), log.events());
    }

    /**
     * Łapie: przekazanie gotowego połączenia zamiast fabryki (slajd „Ograniczenia technik rozrywania zależności”).
     * Start otwiera połączenie na każdy przebieg i zamyka je po nim - drugi przebieg na zamkniętym połączeniu padnie.
     */
    @Test
    @DisplayName("każdy run() otwiera własne połączenie i zamyka je po przebiegu")
    void opensConnectionPerRunAndClosesIt() {
        Runnable reminder = reminder(invoice("FV/2026/0001", "anna@example.com", "89.00", "2026-03-13"));
        reminder.run();
        reminder.run();
        assertEquals(2, opened.size(), "dostawca połączeń wołany raz na przebieg");
        assertTrue(opened.stream().allMatch(ShopDatabase::isClosed), "każde połączenie zamknięte po przebiegu");
        assertEquals(2, log.events().size());
    }

    @Test
    @DisplayName("awaria poczty przerywa przebieg, ale połączenie i tak zostaje zamknięte")
    void connectionIsClosedWhenMailFails() {
        Runnable reminder = newReminderFailingMail(invoice("FV/2026/0001", "anna@example.com", "89.00", "2026-03-13"));
        assertThrows(IllegalStateException.class, reminder::run);
        assertTrue(opened.getFirst().isClosed());
    }

    private Runnable newReminderFailingMail(Invoice invoice) {
        Supplier<ShopDatabase> databases = () -> {
            var db = new ShopDatabase("mem:shop-test").insert(invoice);
            opened.add(db);
            return db;
        };
        Runnable reminder = newReminder(databases, CLOCK, (to, text) -> {
            throw new IllegalStateException("mail server down");
        });
        assumeTrue(reminder != null, "start nie ma szwu – dylemat Feathersa");
        return reminder;
    }
}
