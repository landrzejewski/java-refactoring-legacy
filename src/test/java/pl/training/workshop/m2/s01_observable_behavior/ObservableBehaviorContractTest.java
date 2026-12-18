package pl.training.workshop.m2.s01_observable_behavior;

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
 * Zachowanie obserwowalne {@code PaymentService.pay} - po jednym teście na każdy wiersz tabeli ze slajdu 2.1.
 *
 * <pre>
 * | rodzaj skutku          | test                                                   |
 * | zwracana wartość       | returnsGrossRoundedOnce                                |
 * | wyjątki                | unknownCustomerTypeAndMessage, ...FailsBeforeAnyEffect |
 * | stan po operacji       | declinedPaymentLeavesOrderUnpaidAndSendsNoMail         |
 * | komunikacja            | chargeOnceThenOneMailThenMarkPaid                      |
 * | dane zapisane na zewn. | csvHeaderComesFromFieldNames                           |
 * | zależność od otoczenia | mailAmountFollowsDefaultLocale...                      |
 * </pre>
 *
 * Każdy wariant sceny (start, step1...) dziedziczy te same testy.
 */
abstract class ObservableBehaviorContractTest {
    private static final OrderData ORDER = new OrderData("ZAM-1", "K-1", List.of(
            new OrderLine("A-100", 2, new BigDecimal("45.00")),
            new OrderLine("C-300", 1, new BigDecimal("9.99"))));
    private static final OrderData ORPHAN = new OrderData("ZAM-2", "K-99", List.of(
            new OrderLine("A-100", 1, new BigDecimal("45.00"))));

    private final EventLog log = new EventLog();
    private final Set<String> paid = new HashSet<>();
    private boolean declineCards;
    private Locale originalLocale;

    private final OrderBook book = new OrderBook() {
        private final Map<String, OrderData> orders = Map.of("ZAM-1", ORDER, "ZAM-2", ORPHAN);

        @Override
        public OrderData order(String orderId) {
            return orders.get(orderId);
        }

        @Override
        public String customerEmail(String customerId) {
            return "K-1".equals(customerId) ? "jan@example.com" : null;
        }

        @Override
        public void markPaid(String orderId) {
            paid.add(orderId);
            log.record("paid " + orderId);
        }
    };

    private final PaymentGateway gateway = (orderId, amount) -> {
        if (declineCards) {
            throw new PaymentDeclinedException("card declined");
        }
        log.record("charge " + orderId + " " + amount);
    };

    private final List<String> mailBodies = new java.util.ArrayList<>();
    private final Mailer mailer = (to, subject, body) -> {
        mailBodies.add(body);
        log.record("mail " + to);
    };

    /** Hook wariantu: jak utworzyć serwis płatności w danym kroku. */
    protected abstract Payments newPaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer);

    private Payments service() {
        return newPaymentService(book, gateway, mailer);
    }

    @BeforeEach
    void rememberLocale() {
        originalLocale = Locale.getDefault();
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    @Test
    @DisplayName("wynik: suma netto pozycji razy 1.23, zaokrąglona raz na końcu (99.99 -> 122.99)")
    void returnsGrossRoundedOnce() {
        assertEquals(new BigDecimal("122.99"), service().pay("ZAM-1"));
    }

    @Nested
    @DisplayName("wyjątki: typ, komunikat i moment")
    class Exceptions {
        @Test
        @DisplayName("nieznany klient: UnknownCustomerException z komunikatem 'Unknown customer: K-99'")
        void unknownCustomerTypeAndMessage() {
            var error = assertThrows(UnknownCustomerException.class, () -> service().pay("ZAM-2"));
            assertEquals("Unknown customer: K-99", error.getMessage());
        }

        /** Łapie przeniesienie odczytu adresu za obciążenie karty, np. do wyodrębnionej klasy poczty. */
        @Test
        @DisplayName("nieznany klient: wyjątek PRZED obciążeniem karty - żadnego skutku zewnętrznego")
        void unknownCustomerFailsBeforeAnyEffect() {
            assertThrows(UnknownCustomerException.class, () -> service().pay("ZAM-2"));
            assertEquals(List.of(), log.events());
        }
    }

    /** Łapie przestawienie maila przed obciążenie: klient dostałby potwierdzenie płatności, której nie było. */
    @Test
    @DisplayName("stan: po odmowie zamówienie zostaje nieopłacone, mail nie wychodzi, eksport bez wiersza")
    void declinedPaymentLeavesOrderUnpaidAndSendsNoMail() {
        declineCards = true;
        Payments service = service();
        assertThrows(PaymentDeclinedException.class, () -> service.pay("ZAM-1"));
        assertTrue(paid.isEmpty(), "zamówienie oznaczone jako opłacone mimo odmowy");
        assertEquals(0, log.count("mail"), "mail wysłany mimo odmowy");
        assertEquals("orderId;totalGross\n", service.exportCsv());
    }

    /** Łapie każdą zmianę kolejności skutków i każde podwójne wywołanie. */
    @Test
    @DisplayName("komunikacja: dokładnie jedno obciążenie, potem jeden mail, potem oznaczenie jako opłacone")
    void chargeOnceThenOneMailThenMarkPaid() {
        service().pay("ZAM-1");
        assertEquals(List.of("charge ZAM-1 122.99", "mail jan@example.com", "paid ZAM-1"), log.events());
    }

    /** Łapie Rename pola {@code totalGross} w IDE: kod się kompiluje, a nagłówek dla księgowości się zmienia. */
    @Test
    @DisplayName("dane na zewnątrz: nagłówek CSV 'orderId;totalGross' i wiersz bez zmian")
    void csvHeaderComesFromFieldNames() {
        Payments service = service();
        service.pay("ZAM-1");
        assertEquals("orderId;totalGross\nZAM-1;122.99\n", service.exportCsv());
    }

    @Nested
    @DisplayName("otoczenie: kwota w mailu według domyślnych ustawień regionalnych")
    class Environment {
        /** Łapie „porządek” typu String.format(Locale.ROOT, ...) albo toPlainString() w treści maila. */
        @Test
        @DisplayName("Locale.GERMANY: przecinek dziesiętny (122,99)")
        void mailAmountFollowsDefaultLocaleGermany() {
            Locale.setDefault(Locale.GERMANY);
            service().pay("ZAM-1");
            assertEquals(List.of("Otrzymalismy 122,99 zl za zamowienie ZAM-1"), mailBodies);
        }

        @Test
        @DisplayName("Locale.US: kropka dziesiętna (122.99)")
        void mailAmountFollowsDefaultLocaleUs() {
            Locale.setDefault(Locale.US);
            service().pay("ZAM-1");
            assertEquals(List.of("Otrzymalismy 122.99 zl za zamowienie ZAM-1"), mailBodies);
        }
    }
}
