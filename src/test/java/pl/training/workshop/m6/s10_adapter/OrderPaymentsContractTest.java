package pl.training.workshop.m6.s10_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zachowanie płatności u obu dostawców zapisane PRZED wprowadzeniem Adaptera. Fałszywki dostawców
 * zapisują w {@link EventLog} dokładnie to, co dostały (dokument XML, kwotę, walutę), a dziennik odmów - co
 * zapisał sklep. Każdy wariant musi dać ten sam wynik i te same zdarzenia.
 */
abstract class OrderPaymentsContractTest {
    static final String BANK_OK = "<response><status>OK</status><tx>B-77</tx></response>";
    static final String BANK_DECLINED =
            "<response><status>DECLINED</status><reason>INSUFFICIENT_FUNDS</reason></response>";

    final EventLog log = new EventLog();
    String bankResponse = BANK_OK;
    RuntimeException payApiFailure;

    final BankXmlClient bankXml = xml -> {
        log.record("bank " + xml);
        return bankResponse;
    };

    final PayApi payApi = request -> {
        log.record("payapi " + request.amount().toPlainString() + " " + request.currency() + " " + request.reference());
        if (payApiFailure != null) {
            throw payApiFailure;
        }
        return new ChargeReceipt("P-1");
    };

    final DeclineLog declines = (orderId, reason) -> log.record("declined " + orderId + " " + reason);

    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract OrderPayments newPayments(Provider provider, BankXmlClient bankXml, PayApi payApi,
            DeclineLog declines);

    private OrderPayments payments(Provider provider) {
        return newPayments(provider, bankXml, payApi, declines);
    }

    private static BigDecimal pln(String amount) {
        return new BigDecimal(amount);
    }

    @Nested
    @DisplayName("bank XML (grosze, odmowa w statusie)")
    class BankXml {
        @Test
        @DisplayName("12.34 PLN trafia do banku jako <amount>1234</amount>")
        void amountIsSentInGrosze() {
            assertTrue(payments(Provider.BANK_XML).charge("ZAM-1", pln("12.34")));
            assertEquals(List.of("bank <charge><order>ZAM-1</order><amount>1234</amount>"
                    + "<currency>PLN</currency></charge>"), log.events());
        }

        @Test
        @DisplayName("kwota z jednym miejscem po przecinku: 0.5 PLN to 50 groszy")
        void shortScaleIsConverted() {
            payments(Provider.BANK_XML).charge("ZAM-1", pln("0.5"));
            assertTrue(log.events().getFirst().contains("<amount>50</amount>"));
        }

        /**
         * Łapie: „ujednolicenie” precyzji przez zaokrąglenie w adapterze ({@code setScale(2, HALF_UP)}).
         * Stary kod rzucał {@link ArithmeticException} z {@code longValueExact} i nie wołał banku.
         */
        @Test
        @DisplayName("12.345 PLN kończy się ArithmeticException, bank nie jest wołany")
        void subGroszAmountIsRejectedBeforeCallingBank() {
            OrderPayments payments = payments(Provider.BANK_XML);
            assertThrows(ArithmeticException.class, () -> payments.charge("ZAM-1", pln("12.345")));
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("odmowa w statusie daje false i powód w dzienniku odmów")
        void declineStatusBecomesFalseWithReason() {
            bankResponse = BANK_DECLINED;
            assertFalse(payments(Provider.BANK_XML).charge("ZAM-1", pln("12.34")));
            assertEquals("declined ZAM-1 INSUFFICIENT_FUNDS", log.events().getLast());
        }

        @Test
        @DisplayName("odpowiedź bez statusu OK i bez powodu: odmowa z powodem unknown")
        void unexpectedResponseIsDeclineWithUnknownReason() {
            bankResponse = "<response><status>ERROR</status></response>";
            assertFalse(payments(Provider.BANK_XML).charge("ZAM-1", pln("12.34")));
            assertEquals("declined ZAM-1 unknown", log.events().getLast());
        }
    }

    @Nested
    @DisplayName("PayApi (złote, odmowa wyjątkiem)")
    class PayApiProvider {
        @Test
        @DisplayName("PayApi dostaje kwotę w złotych, walutę PLN i numer zamówienia jako referencję")
        void payApiGetsPlnAndOrderId() {
            assertTrue(payments(Provider.PAY_API).charge("ZAM-1", pln("12.34")));
            assertEquals(List.of("payapi 12.34 PLN ZAM-1"), log.events());
        }

        /** Łapie: przeliczenie na grosze albo zaokrąglenie we wspólnym kodzie „dla obu dostawców”. */
        @Test
        @DisplayName("12.345 PLN idzie do PayApi bez zmian (inna precyzja niż w banku)")
        void payApiGetsAmountUnchanged() {
            assertTrue(payments(Provider.PAY_API).charge("ZAM-1", pln("12.345")));
            assertEquals(List.of("payapi 12.345 PLN ZAM-1"), log.events());
        }

        @Test
        @DisplayName("odmowa wyjątkiem daje false i ten sam wpis w dzienniku co odmowa banku")
        void declineExceptionBecomesFalseWithReason() {
            payApiFailure = new PaymentDeclinedException("CARD_EXPIRED");
            assertFalse(payments(Provider.PAY_API).charge("ZAM-1", pln("12.34")));
            assertEquals("declined ZAM-1 CARD_EXPIRED", log.events().getLast());
        }

        /** Łapie: adapter łapiący {@code RuntimeException} - awaria techniczna to nie odmowa klienta. */
        @Test
        @DisplayName("awaria techniczna PayApi leci dalej jako wyjątek i nie trafia do dziennika odmów")
        void technicalFailurePropagates() {
            payApiFailure = new IllegalStateException("timeout");
            OrderPayments payments = payments(Provider.PAY_API);
            var error = assertThrows(IllegalStateException.class, () -> payments.charge("ZAM-1", pln("12.34")));
            assertEquals("timeout", error.getMessage());
            assertEquals(0, log.count("declined"));
        }
    }

    @Nested
    @DisplayName("wybór dostawcy")
    class Selection {
        /**
         * Łapie: {@code switch (provider)} w miejscu wyboru adaptera - na {@code null} rzuca
         * {@link NullPointerException}, a stary {@code if/else} kierował brak konfiguracji do PayApi.
         */
        @Test
        @DisplayName("brak dostawcy w konfiguracji (null) kieruje płatność do PayApi, jak w starym kodzie")
        void nullProviderFallsBackToPayApi() {
            assertTrue(newPayments(null, bankXml, payApi, declines).charge("ZAM-1", pln("10.00")));
            assertEquals(List.of("payapi 10.00 PLN ZAM-1"), log.events());
        }

        @Test
        @DisplayName("każde obciążenie to dokładnie jedno wywołanie dostawcy, a kolejne zamówienia idą do tego samego")
        void eachChargeCallsProviderOnce() {
            OrderPayments payments = payments(Provider.BANK_XML);
            payments.charge("ZAM-1", pln("1.00"));
            payments.charge("ZAM-2", pln("2.00"));
            assertEquals(2, log.count("bank"));
            assertEquals(0, log.count("payapi"));
        }
    }
}
