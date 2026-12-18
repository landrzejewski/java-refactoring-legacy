package pl.training.workshop.m5.s01_pull_up;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Trzy rodzaje płatności. Wspólne dla start i wszystkich kroków. Każda płatność jest trzymana i wołana jako
 * {@link PaymentView}, czyli przez typ bazowy - tylko tak wychodzi pole podklasy, które ukrywa pole bazowe.
 */
abstract class PullUpContractTest {
    private static final Instant NOW = Instant.parse("2026-12-18T10:15:00Z");
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    /** Hook wariantu: {@code new CardPayment(reference, amount, clock)}. */
    protected abstract PaymentView card(String reference, BigDecimal amount, Clock clock);

    /** Hook wariantu: {@code new TransferPayment(reference, amount, clock)}. */
    protected abstract PaymentView transfer(String reference, BigDecimal amount, Clock clock);

    /** Hook wariantu: {@code new BlikPayment(amount, clock)}. */
    protected abstract PaymentView blik(BigDecimal amount, Clock clock);

    /** Hook wariantu: zeruje statyczne liczniki numeracji (globalny stan między testami). */
    protected abstract void resetSequences();

    @BeforeEach
    void resetGlobalState() {
        resetSequences();
    }

    private PaymentView card() {
        return card("TXN-7781", new BigDecimal("120.00"), clock);
    }

    private PaymentView transfer() {
        return transfer("Zamówienie ZAM-12", new BigDecimal("89.99"), clock);
    }

    private PaymentView blik() {
        return blik(new BigDecimal("15.50"), clock);
    }

    @Nested
    @DisplayName("describe() - porównujemy zachowanie, nie zapis")
    class Describe {
        @Test
        @DisplayName("karta: „karta: 120.00”")
        void cardDescription() {
            assertEquals("karta: 120.00", card().describe());
        }

        /** {@code String.format("przelew: %s", amount)} i konkatenacja dają ten sam tekst - to ta sama metoda. */
        @Test
        @DisplayName("przelew: „przelew: 89.99”")
        void transferDescription() {
            assertEquals("przelew: 89.99", transfer().describe());
        }

        @Test
        @DisplayName("BLIK: „BLIK: 15.50”")
        void blikDescription() {
            assertEquals("BLIK: 15.50", blik().describe());
        }
    }

    @Nested
    @DisplayName("pola przeniesione w górę")
    class PulledUpFields {
        /**
         * Łapie naiwny Pull Up Field: pole {@code amount} dodane w {@code Payment}, ale deklaracja w podklasie
         * została. Pole podklasy przesłania pole bazowe, konstruktor podklasy ustawia swoje, a {@code total()}
         * z klasy bazowej czyta bazowe - {@code null}. Wywołanie przez typ bazowy to pokazuje.
         */
        @Test
        @DisplayName("total() przez typ bazowy zwraca kwotę dla każdego podtypu")
        void totalEqualsAmountForEverySubtype() {
            assertEquals(new BigDecimal("120.00"), card().total());
            assertEquals(new BigDecimal("89.99"), transfer().total());
            assertEquals(new BigDecimal("15.50"), blik().total());
        }

        @Test
        @DisplayName("createdAt to chwila z zegara dla każdego podtypu")
        void createdAtComesFromClock() {
            for (PaymentView payment : List.of(card(), transfer(), blik())) {
                assertEquals(NOW, payment.createdAt(), payment.number());
            }
        }

        /**
         * Łapie przeniesienie {@code static int sequence} do klasy bazowej przy Pull Up Constructor Body: pole
         * statyczne w klasie bazowej to jeden licznik dla wszystkich podklas, więc przelew dostałby numer 3.
         */
        @Test
        @DisplayName("każdy rodzaj płatności numeruje się osobno od 1")
        void eachKindHasItsOwnSequence() {
            assertEquals("KARTA/1", card().number());
            assertEquals("KARTA/2", card().number());
            assertEquals("PRZELEW/1", transfer().number());
            assertEquals("BLIK/1", blik().number());
        }
    }

    @Nested
    @DisplayName("reference - ta sama nazwa, inne znaczenie, zostaje w podklasach")
    class Reference {
        @Test
        @DisplayName("karta: numer transakcji u operatora")
        void cardReferenceIsOperatorTransaction() {
            assertEquals("TXN-7781", ((Referenced) card()).reference());
        }

        @Test
        @DisplayName("przelew: tytuł przelewu")
        void transferReferenceIsTitle() {
            assertEquals("Zamówienie ZAM-12", ((Referenced) transfer()).reference());
        }

        /**
         * Łapie przeniesienie {@code reference} do {@code Payment}: BLIK dostałby pole bez znaczenia (null). Samo
         * {@code instanceof Referenced} nie wystarczy, bo pole i metodę można przenieść w górę bez
         * {@code implements Referenced} - dlatego test sprawdza też pola i metody publiczne całej hierarchii BLIK.
         */
        @Test
        @DisplayName("BLIK nie ma reference (ani pola, ani metody w hierarchii)")
        void blikHasNoReference() {
            PaymentView blik = blik();
            assertFalse(blik instanceof Referenced);
            for (Class<?> type = blik.getClass(); type != null; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    assertNotEquals("reference", field.getName(), type.getSimpleName());
                }
            }
            for (Method method : blik.getClass().getMethods()) {
                assertNotEquals("reference", method.getName());
            }
        }
    }
}
