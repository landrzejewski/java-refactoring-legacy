package pl.training.exercises.m2.ex01_refund_effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Skutki obserwowalne {@code RefundService.refund} - jeden test (albo grupa) na każdy wiersz tabeli z README.
 * Zanim przeczytasz ten plik, wypełnij tabelę samodzielnie i porównaj.
 */
abstract class RefundEffectsContractTest {
    private static final Map<String, ReturnData> RETURNS = Map.of(
            "R-1", new ReturnData("R-1", "ZAM-1", "600100200", new BigDecimal("249.00"), false),
            "R-2", new ReturnData("R-2", "ZAM-2", "600100200", new BigDecimal("120.00"), true),
            "R-3", new ReturnData("R-3", "ZAM-3", "600100200", new BigDecimal("59.90"), true),
            "R-4", new ReturnData("R-4", "ZAM-4", "600100200", new BigDecimal("5.00"), false),
            "R-5", new ReturnData("R-5", "ZAM-5", "600100200", new BigDecimal("80.00"), false));

    private final EventLog log = new EventLog();
    private final Set<String> refunded = new HashSet<>(Set.of("R-5"));
    private boolean gatewayDown;
    private Locale originalLocale;

    private final ReturnBook book = new ReturnBook() {
        @Override
        public ReturnData find(String returnId) {
            return RETURNS.get(returnId);
        }

        @Override
        public boolean isRefunded(String returnId) {
            return refunded.contains(returnId);
        }

        @Override
        public void markRefunded(String returnId) {
            refunded.add(returnId);
            log.record("refunded " + returnId);
        }
    };

    private final RefundGateway gateway = (orderId, amount) -> {
        if (gatewayDown) {
            throw new IllegalStateException("gateway unavailable");
        }
        log.record("gateway " + orderId + " " + amount);
    };
    private final Ledger ledger = line -> log.record("ledger " + line);
    private final SmsSender sms = (phone, text) -> log.record("sms " + phone + " " + text);

    protected abstract Refunds newRefundService(ReturnBook book, RefundGateway gateway, Ledger ledger, SmsSender sms);

    private Refunds service() {
        return newRefundService(book, gateway, ledger, sms);
    }

    @BeforeEach
    void fixLocale() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    @Nested
    @DisplayName("wynik")
    class Result {
        @Test
        @DisplayName("nieotwarty towar powyżej 100 zł: pełna kwota")
        void fullAmount() {
            assertEquals(new BigDecimal("249.00"), service().refund("R-1"));
        }

        @Test
        @DisplayName("otwarty towar: 85% zapłaconej kwoty (120.00 -> 102.00)")
        void openedPackage() {
            assertEquals(new BigDecimal("102.00"), service().refund("R-2"));
        }

        @Test
        @DisplayName("otwarty i poniżej 100 zł: 85% zaokrąglone, potem minus 9.99 (59.90 -> 40.93)")
        void openedAndSmall() {
            assertEquals(new BigDecimal("40.93"), service().refund("R-3"));
        }

        @Test
        @DisplayName("potrącenie większe niż kwota: 0.00, nie kwota ujemna")
        void neverNegative() {
            assertEquals(new BigDecimal("0.00"), service().refund("R-4"));
        }
    }

    @Nested
    @DisplayName("wyjątki: typ, komunikat, moment")
    class Exceptions {
        @Test
        @DisplayName("nieznany zwrot: IllegalArgumentException 'Unknown return: R-9', bez skutków")
        void unknownReturn() {
            var error = assertThrows(IllegalArgumentException.class, () -> service().refund("R-9"));
            assertEquals("Unknown return: R-9", error.getMessage());
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("zwrot już rozliczony: IllegalStateException, bez drugiej wypłaty")
        void alreadyRefunded() {
            var error = assertThrows(IllegalStateException.class, () -> service().refund("R-5"));
            assertEquals("Return R-5 already refunded", error.getMessage());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("stan po operacji")
    class State {
        @Test
        @DisplayName("po zwrocie zgłoszenie jest rozliczone")
        void markedRefunded() {
            service().refund("R-1");
            assertTrue(refunded.contains("R-1"));
        }

        @Test
        @DisplayName("awaria bramki: zgłoszenie nierozliczone, brak korekty i SMS")
        void gatewayFailureChangesNothing() {
            gatewayDown = true;
            assertThrows(IllegalStateException.class, () -> service().refund("R-1"));
            assertTrue(!refunded.contains("R-1"));
            assertEquals(List.of(), log.events());
        }
    }

    @Test
    @DisplayName("komunikacja i kolejność: bramka, dziennik księgowy, rozliczenie, SMS - każde raz")
    void effectsInOrder() {
        service().refund("R-3");
        assertEquals(List.of(
                "gateway ZAM-3 40.93",
                "ledger KOREKTA;R-3;ZAM-3;-40.93",
                "refunded R-3",
                "sms 600100200 Zwrot 40.93 zl za ZAM-3"), log.events());
    }

    @Test
    @DisplayName("dane na zewnątrz: wiersz korekty z kwotą ujemną i kropką, niezależnie od ustawień regionalnych")
    void ledgerLineFormat() {
        Locale.setDefault(Locale.GERMANY);
        service().refund("R-2");
        assertEquals(List.of("ledger KOREKTA;R-2;ZAM-2;-102.00"), log.eventsStartingWith("ledger"));
    }

    @Test
    @DisplayName("otoczenie: kwota w SMS według domyślnych ustawień regionalnych (GERMANY -> 102,00)")
    void smsFollowsDefaultLocale() {
        Locale.setDefault(Locale.GERMANY);
        service().refund("R-2");
        assertEquals(List.of("sms 600100200 Zwrot 102,00 zl za ZAM-2"), log.eventsStartingWith("sms"));
    }
}
