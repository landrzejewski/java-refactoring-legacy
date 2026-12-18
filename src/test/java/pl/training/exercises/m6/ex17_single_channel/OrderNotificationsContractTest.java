package pl.training.exercises.m6.ex17_single_channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;

/** Powiadomienia o zamówieniu. Wspólne dla start (Twój kod) i solution. */
abstract class OrderNotificationsContractTest {
    private final EventLog log = new EventLog();
    private boolean smtpDown;

    private final Mailer mailer = (to, subject, body) -> {
        if (smtpDown) {
            throw new IllegalStateException("smtp down");
        }
        log.record("mail " + to + " | " + subject + " | " + body);
    };

    protected abstract OrderNotifications newNotifier(Mailer mailer);

    /** Hook: wariant po usunięciu wzorca (solution). */
    protected boolean patternRemoved() {
        return false;
    }

    private OrderNotifications notifier() {
        return newNotifier(mailer);
    }

    @Nested
    @DisplayName("treść i adresaci")
    class Messages {
        @Test
        @DisplayName("potwierdzenie: e-mail z numerem zamówienia w temacie i treści")
        void confirmationGoesByEmail() {
            notifier().orderConfirmed("jan@example.com", "600100200", "ZAM-1");
            assertEquals(List.of("mail jan@example.com | Zamówienie ZAM-1 | Dziękujemy za zamówienie ZAM-1."),
                    log.events());
        }

        /**
         * Łapie: usunięcie bloku try/catch razem z e-mailem w catch. W start „próba SMS-a” zawsze kończyła się
         * wyjątkiem, więc jedynym obserwowalnym skutkiem był e-mail z bloku catch.
         */
        @Test
        @DisplayName("wysyłka: dokładnie jeden e-mail (ścieżka z bloku catch w start)")
        void shippedFallsBackToEmail() {
            notifier().orderShipped("jan@example.com", "600100200", "ZAM-1");
            assertEquals(List.of("mail jan@example.com | Wysyłka ZAM-1 | Paczka ZAM-1 w drodze."), log.events());
        }

        @Test
        @DisplayName("anulowanie: dokładnie jeden e-mail")
        void cancelledFallsBackToEmail() {
            notifier().orderCancelled("ola@example.com", null, "ZAM-2");
            assertEquals(List.of("mail ola@example.com | Anulowanie ZAM-2 | Zamówienie ZAM-2 zostało anulowane."),
                    log.events());
        }
    }

    @Nested
    @DisplayName("błędy")
    class Failures {
        /**
         * Łapie: e-mail przeniesiony z bloku catch do {@code try { ... } catch (RuntimeException e) { }} „dla
         * bezpieczeństwa” - awaria poczty zniknęłaby bez śladu. W start wyjątek z {@code Mailer} leci dalej, bo
         * wyjątku zgłoszonego w bloku catch nie łapie żaden catch tej samej instrukcji try.
         */
        @Test
        @DisplayName("awaria poczty przy wysyłce nie jest połykana")
        void mailerFailurePropagates() {
            smtpDown = true;
            var error = assertThrows(IllegalStateException.class,
                    () -> notifier().orderShipped("jan@example.com", "600100200", "ZAM-1"));
            assertEquals("smtp down", error.getMessage());
        }
    }

    @Nested
    @DisplayName("struktura (tylko rozwiązanie)")
    class Structure {
        @Test
        @DisplayName("bez dostawcy kanału, bez interfejsu kanału i bez UnsupportedOperationException")
        void noSpeculativeChannel() {
            assumeTrue(patternRemoved(), "start ma jeszcze kanał na zapas");
            String code = Sources.javaFiles(newNotifier(mailer).getClass().getPackageName()).stream()
                    .map(Sources::read)
                    .map(source -> source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", ""))
                    .reduce("", String::concat);
            assertFalse(code.contains("UnsupportedOperationException"), "metody-atrapy");
            assertFalse(code.contains("ChannelProvider"), "dostawca bez reguły wyboru");
            assertFalse(code.contains("interface NotificationChannel"), "interfejs z jedną implementacją");
        }
    }
}
