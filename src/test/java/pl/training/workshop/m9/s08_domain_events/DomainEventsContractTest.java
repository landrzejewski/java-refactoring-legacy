package pl.training.workshop.m9.s08_domain_events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/**
 * Płatność zamówienia i reakcje modułów (slajd 9.8) - testy wspólne dla wszystkich wariantów.
 *
 * <p>Anna płaci za zamówienie Z1 na 259,90 zł: dostaje 25 punktów (1 punkt za pełne 10 zł), wysyłka planuje
 * paczkę, a powiadomienia wysyłają e-mail. Awarie odtwarzamy deterministycznie: {@link Database#failNextCommit}
 * psuje zatwierdzenie wskazanej transakcji (np. zapisu punktów w module lojalności).
 *
 * <p>Świadome zmiany zachowania opisują hooki: {@link #publishesEvents()} (krok 1: przy awarii odbiorcy
 * zamówienie zostaje opłacone), {@link #usesOutbox()} (krok 2: nieudane dostarczenie czeka w skrzynce),
 * {@link #deliversAsynchronously()} (krok 3: płatność nie zależy od odbiorców). Testy idempotentności
 * i kolejności są w {@code Step3Test} i {@code Step4Test}.
 */
abstract class DomainEventsContractTest {
    protected static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC);
    private static final String PAID_MAIL = "mail anna: Zamówienie Z1 opłacone";
    private static final String SHIPPED_MAIL = "mail anna: Zamówienie Z1 wysłane";

    protected final Database db = new Database();
    protected final EventLog log = new EventLog();
    protected Shop shop;

    private final PaymentGateway gateway = (orderId, amount) -> log.record("charge " + orderId + " " + amount);
    private final Mailer mailer = (to, text) -> log.record("mail " + to + ": " + text);

    /** Hook wariantu: punkt wejścia (konstruktor {@code ShopApp}). */
    protected abstract Shop newShop(Database db, PaymentGateway gateway, Mailer mailer, Clock clock);

    /** Hook wariantu: pakiet wariantu, do testów zależności. */
    protected abstract String variantPackage();

    /** Od kroku 1: moduł zamówień publikuje zdarzenia zamiast wołać odbiorców. */
    protected boolean publishesEvents() {
        return false;
    }

    /** Od kroku 2: zdarzenie zapisuje się w skrzynce nadawczej, w transakcji ze zmianą stanu. */
    protected boolean usesOutbox() {
        return false;
    }

    /** Od kroku 3: przekaźnik działa osobno, płatność nie czeka na odbiorców. */
    protected boolean deliversAsynchronously() {
        return false;
    }

    @BeforeEach
    void placeOrder() {
        shop = newShop(db, gateway, mailer, CLOCK);
        shop.placeOrder("Z1", "anna", new BigDecimal("259.90"));
    }

    protected List<String> mails() {
        return log.eventsStartingWith("mail");
    }

    @Nested
    @DisplayName("przebieg bez awarii")
    class HappyPath {
        @Test
        @DisplayName("płatność obciąża kartę raz, nalicza punkty, planuje wysyłkę i wysyła e-mail")
        void paymentTriggersEveryReactionOnce() {
            shop.pay("Z1");
            shop.deliverPendingEvents();

            assertEquals("PAID", shop.orderStatus("Z1"));
            assertEquals(25, shop.points("anna"));
            assertEquals(1, shop.shipmentsScheduled("Z1"));
            assertEquals(List.of("charge Z1 259.90", PAID_MAIL), log.events());
        }

        @Test
        @DisplayName("kolejny przebieg przekaźnika nie powtarza dostarczonych zdarzeń")
        void secondRelayRunDeliversNothing() {
            shop.pay("Z1");
            shop.deliverPendingEvents();
            shop.deliverPendingEvents();

            assertEquals(25, shop.points("anna"));
            assertEquals(1, shop.shipmentsScheduled("Z1"));
            assertEquals(List.of(PAID_MAIL), mails());
        }

        @Test
        @DisplayName("e-mail o płatności przychodzi przed e-mailem o wysyłce")
        void paidMailBeforeShippedMail() {
            shop.pay("Z1");
            shop.deliverPendingEvents();
            shop.ship("Z1");
            shop.deliverPendingEvents();

            assertEquals("SHIPPED", shop.orderStatus("Z1"));
            assertEquals(List.of(PAID_MAIL, SHIPPED_MAIL), mails());
        }
    }

    @Nested
    @DisplayName("awaria modułu lojalności")
    class LoyaltyFailure {
        /**
         * Start: wyjątek lojalności po obciążeniu karty zostawia zamówienie nieopłacone (obciążone, ale nieopłacone).
         * Kroki 1-2: zdarzenie synchroniczne odwraca zależność, ale nie usuwa sprzężenia czasowego - pay() nadal pada.
         * Od kroku 3 płatność się udaje, a nieudane dostarczenie jest ponawiane w następnym przebiegu przekaźnika.
         */
        @Test
        @DisplayName("start: obciążone, ale nieopłacone; kroki 1-2: pay() pada; od kroku 3: płatność udana, punkty ponowione")
        void loyaltyFailureAndPayment() {
            db.failNextCommit("loyalty.award");

            if (deliversAsynchronously()) {
                shop.pay("Z1");
                assertEquals("PAID", shop.orderStatus("Z1"));
                shop.deliverPendingEvents(); // pierwsza próba: lojalność pada
                assertEquals(0, shop.points("anna"));
                shop.deliverPendingEvents(); // ponowienie w następnym przebiegu
            } else {
                assertThrows(IllegalStateException.class, () -> shop.pay("Z1"));
                assertEquals(publishesEvents() ? "PAID" : "NEW", shop.orderStatus("Z1"));
                assertEquals(List.of("charge Z1 259.90"), log.events()); // karta obciążona, klient bez e-maila
                assertEquals(0, shop.points("anna"));
                assertEquals(0, shop.shipmentsScheduled("Z1"));
                if (!usesOutbox()) {
                    return; // bez skrzynki skutki płatności przepadły
                }
                shop.deliverPendingEvents(); // zdarzenie czekało w skrzynce nadawczej
            }
            assertEquals(25, shop.points("anna"));
            assertEquals(1, shop.shipmentsScheduled("Z1"));
            assertEquals(List.of(PAID_MAIL), mails());
        }
    }

    @Nested
    @DisplayName("transakcja zapisu płatności")
    class Transaction {
        /**
         * Łapie zapis do skrzynki poza transakcją markPaid (problem podwójnego zapisu): po wycofaniu nie może
         * zostać ani zmiana statusu, ani wiersz skrzynki, więc nikt nie dostanie zdarzenia o niezapisanym fakcie.
         */
        @Test
        @DisplayName("wycofana transakcja nie zostawia ani zmiany statusu, ani wiersza w skrzynce nadawczej")
        void rollbackLeavesNeitherStatusNorOutboxRow() {
            db.failNextCommit("orders.markPaid");

            assertThrows(IllegalStateException.class, () -> shop.pay("Z1"));
            assertEquals("NEW", shop.orderStatus("Z1"));
            assertTrue(db.table("outbox").isEmpty());
            shop.deliverPendingEvents();
            // start woła lojalność przed zapisem statusu: punkty za zamówienie, które nie jest opłacone
            assertEquals(publishesEvents() ? 0 : 25, shop.points("anna"));
            assertEquals(0, shop.shipmentsScheduled("Z1"));
        }
    }

    @Nested
    @DisplayName("zależności między modułami")
    class Structure {
        private SourceDependencies dependencies() {
            return SourceDependencies.ofPackage(variantPackage());
        }

        /** Nowy odbiorca płatności (np. statystyki) nie wymaga zmian w module zamówień. */
        @Test
        @DisplayName("moduł zamówień nie zna odbiorców płatności")
        void ordersDoNotKnowReceivers() {
            Set<String> ordersDependencies = dependencies().dependencies().stream()
                    .filter(dependency -> dependency.startsWith("orders ->"))
                    .collect(Collectors.toSet());
            assertEquals(publishesEvents()
                            ? Set.of("orders -> events")
                            : Set.of("orders -> loyalty", "orders -> notifications", "orders -> shipping"),
                    ordersDependencies);
        }

        @Test
        @DisplayName("brak cykli: odbiorcy nie wracają do zamówień po dane, bo dostają je w zdarzeniu")
        void noCycles() {
            assertEquals(publishesEvents() ? Set.of() : Set.of("loyalty <-> orders"), dependencies().cycles());
        }

        /**
         * Łapie „polecenie przebrane za zdarzenie”: komunikat PointsCalculated z punktami policzonymi przez
         * zamówienia nie odwraca zależności - nadawca nadal zna regułę odbiorcy.
         */
        @Test
        @DisplayName("moduł zamówień nie zna reguły punktów (zdarzenie niesie fakty, a nie decyzje odbiorcy)")
        void ordersDoNotKnowPointsRule() {
            for (var file : Sources.javaFiles(variantPackage() + ".orders")) {
                assertFalse(Sources.read(file).toLowerCase(Locale.ROOT).contains("point"), file.toString());
            }
        }
    }

    /**
     * Scenariusz dla Step3Test i Step4Test: przekaźnik pada po przekazaniu zdarzenia odbiorcom, a przed
     * oznaczeniem go jako dostarczonego. Następny przebieg dostarcza je ponownie (co najmniej raz).
     */
    protected void relayCrashesAfterDeliveryThenRetries() {
        shop.pay("Z1");
        db.failNextCommit("outbox.markDelivered");
        assertThrows(IllegalStateException.class, shop::deliverPendingEvents);
        shop.deliverPendingEvents();
        assertTrue(db.table("outbox").values().stream().allMatch(entry -> entry.toString().contains("delivered=true")));
    }

    /**
     * Scenariusz dla Step3Test i Step4Test: zamówienie opłacone i wysłane, zanim przekaźnik ruszył; dostarczenie
     * OrderPaid pada na lojalności, OrderShipped tego samego zamówienia czeka w skrzynce za nim.
     */
    protected void paidEventFailsWhileShippedEventWaits() {
        shop.pay("Z1");
        shop.ship("Z1");
        db.failNextCommit("loyalty.award");
        shop.deliverPendingEvents();
        shop.deliverPendingEvents();
    }

    protected static String paidMail() {
        return PAID_MAIL;
    }

    protected static String shippedMail() {
        return SHIPPED_MAIL;
    }
}
