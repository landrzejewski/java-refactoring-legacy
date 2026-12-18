package pl.training.workshop.m5.s08_constructor_call;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * E-maile do klienta przed i po wyodrębnieniu klasy bazowej. Wspólne dla start i wszystkich kroków.
 * Wiadomości są wołane przez {@link CustomerMessage}, czyli przez typ bazowy.
 */
abstract class ConstructorCallContractTest {
    /** Hook wariantu: {@code new OrderShippedEmail(...)}. */
    protected abstract CustomerMessage newShippedEmail(String recipient, String orderNumber, String trackingNumber);

    /** Hook wariantu: {@code new OrderCancelledEmail(...)}. */
    protected abstract CustomerMessage newCancelledEmail(String recipient, String orderNumber, String reason);

    private CustomerMessage shipped() {
        return newShippedEmail("jan@example.com", "ZAM-1", "PX-77");
    }

    private CustomerMessage cancelled() {
        return newCancelledEmail("ewa@example.com", "ZAM-2", "brak towaru");
    }

    @Nested
    @DisplayName("temat")
    class Subject {
        /**
         * Łapie naiwny Pull Up: konstruktor {@code CustomerEmail} woła nadpisywaną {@code buildSubject()}, która
         * czyta pole podklasy - jeszcze niezainicjalizowane. Temat brzmi wtedy „Zamówienie null wysłane”.
         */
        @Test
        @DisplayName("temat zawiera numer zamówienia dla każdego rodzaju wiadomości")
        void subjectContainsOrderNumberForEveryKind() {
            for (CustomerMessage message : List.of(shipped(), cancelled())) {
                assertFalse(message.subject().contains("null"), message.subject());
            }
            assertTrue(shipped().subject().contains("ZAM-1"));
            assertTrue(cancelled().subject().contains("ZAM-2"));
        }

        @Test
        @DisplayName("temat wiadomości o wysyłce")
        void shippedSubject() {
            assertEquals("Zamówienie ZAM-1 wysłane", shipped().subject());
        }

        @Test
        @DisplayName("temat wiadomości o anulowaniu")
        void cancelledSubject() {
            assertEquals("Zamówienie ZAM-2 anulowane", cancelled().subject());
        }
    }

    @Nested
    @DisplayName("treść i adresat")
    class Body {
        @Test
        @DisplayName("treść wiadomości o wysyłce bez zmian")
        void shippedBody() {
            assertEquals("Dzień dobry,\nzamówienie ZAM-1 jest w drodze, numer przesyłki PX-77.\nZespół ShopLegacy",
                    shipped().body());
        }

        @Test
        @DisplayName("treść wiadomości o anulowaniu bez zmian")
        void cancelledBody() {
            assertEquals("Dzień dobry,\nzamówienie ZAM-2 zostało anulowane. Powód: brak towaru.\nZespół ShopLegacy",
                    cancelled().body());
        }

        @Test
        @DisplayName("adresat z konstruktora")
        void recipient() {
            assertEquals("jan@example.com", shipped().recipient());
            assertEquals("ewa@example.com", cancelled().recipient());
        }
    }
}
