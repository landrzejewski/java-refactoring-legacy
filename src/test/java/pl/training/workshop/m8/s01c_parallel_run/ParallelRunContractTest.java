package pl.training.workshop.m8.s01c_parallel_run;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.workshop.m8.s01c_parallel_run.ShadowEvent.Kind;

/**
 * Kontrakt weryfikacji w cieniu (slajd 8.1). Klient zawsze dostaje wynik starej reguły, a skutki
 * (zapis i e-mail) wykonują się dokładnie raz, w tej samej kolejności. Od step3 raport dostaje wpis
 * dla każdego żądania - hook {@link #runsShadow()} rozgałęzia oczekiwanie.
 *
 * <p>Zegar przesuwa się o sekundę przy każdym odczycie ({@link TickingClock}), więc stary i nowy planer
 * dostają różne „teraz”. Termin ważności musi być wyłączony z porównania.
 */
abstract class ParallelRunContractTest {
    private static final Instant NOW = Instant.parse("2026-12-18T10:00:00Z");
    private static final Instant VALID_UNTIL = Instant.parse("2026-12-25T10:00:00Z");

    private final EventLog log = new EventLog();
    private final List<ShadowEvent> report = new ArrayList<>();
    private final Quotes quotes = quotes(
            (quoteId, total) -> log.record("save " + quoteId + " " + total),
            (to, subject, body) -> log.record("mail " + to + " " + subject + " | " + body),
            new TickingClock(NOW),
            report::add);

    /** Hook wariantu: punkt wejścia {@code QuoteApplication.create(store, mailer, clock, report)}. */
    protected abstract Quotes quotes(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report);

    /** Hook wariantu: czy działa już weryfikacja w cieniu (od step3). */
    protected abstract boolean runsShadow();

    private static CartLine line(String sku, int quantity, String unitPrice) {
        return new CartLine(sku, quantity, new BigDecimal(unitPrice));
    }

    private static Cart cart(CartLine... lines) {
        return new Cart("K1", "anna@example.com", List.of(lines));
    }

    private static final Cart THREE_BOOKS = cart(line("BOOK-1", 3, "89.00"));
    private static final Cart TEN_CABLES = cart(line("CABLE-1", 10, "19.90"));
    private static final Cart TEN_BOOKS_AND_GIFT_CARD = cart(line("BOOK-1", 10, "89.00"), line("GIFT-100", 1, "100.00"));

    @Nested
    @DisplayName("zachowanie widoczne dla klienta (każdy wariant)")
    class ClientView {
        @Test
        @DisplayName("odpowiedź: numer oferty, kwota według starej reguły, ważność 7 dni od pierwszego odczytu zegara")
        void responseFromLegacyRule() {
            assertEquals(new QuoteResponse("OF-K1", new BigDecimal("267.00"), VALID_UNTIL), quotes.quote(THREE_BOOKS));
        }

        @Test
        @DisplayName("skutki wykonują się raz i w kolejności: zapis oferty, potem e-mail")
        void effectsOnceInOrder() {
            quotes.quote(THREE_BOOKS);
            assertEquals(List.of(
                    "save OF-K1 267.00",
                    "mail anna@example.com Oferta OF-K1 | Do zapłaty 267.00 zł"), log.events());
        }

        @Test
        @DisplayName("ukryta reguła: rabat 5% dopiero od 11 sztuk, a karty podarunkowe się nie liczą")
        void quantityDiscountRules() {
            assertAll(
                    () -> assertEquals(new BigDecimal("199.00"), quotes.quote(TEN_CABLES).total()),
                    () -> assertEquals(new BigDecimal("930.05"), quotes.quote(cart(line("BOOK-1", 11, "89.00"))).total()),
                    () -> assertEquals(new BigDecimal("990.00"), quotes.quote(TEN_BOOKS_AND_GIFT_CARD).total()));
        }

        @Test
        @DisplayName("w trybie cienia klient też dostaje dokładnie jeden e-mail i jeden zapis na ofertę")
        void exactlyOneEmailPerQuote() {
            quotes.quote(THREE_BOOKS);
            quotes.quote(TEN_CABLES);
            quotes.quote(TEN_BOOKS_AND_GIFT_CARD);
            assertEquals(3, log.count("mail"));
            assertEquals(3, log.count("save"));
        }
    }

    @Nested
    @DisplayName("raport weryfikacji w cieniu")
    class Report {
        @Test
        @DisplayName("rozbieżność: klient dostaje wynik starej reguły, raport ma wejście, oba plany i rodzaj")
        void mismatchKeepsLegacyAnswer() {
            QuoteResponse response = quotes.quote(TEN_CABLES);

            assertEquals(new BigDecimal("199.00"), response.total());
            if (!runsShadow()) {
                assertEquals(List.of(), report);
                return;
            }
            assertEquals(1, report.size());
            ShadowEvent event = report.getFirst();
            assertAll(
                    () -> assertEquals(Kind.MISMATCH, event.kind()),
                    () -> assertEquals(TEN_CABLES, event.input()),
                    () -> assertEquals(new BigDecimal("199.00"), event.authoritative().response().total()),
                    () -> assertEquals(new BigDecimal("189.05"), event.shadow().response().total()));
        }

        @Test
        @DisplayName("wyjątek nowej implementacji jest raportowany i nie dociera do klienta")
        void failureDoesNotReachClient() {
            QuoteResponse response = quotes.quote(TEN_BOOKS_AND_GIFT_CARD);

            assertEquals(new BigDecimal("990.00"), response.total());
            assertEquals(1, log.count("mail"));
            if (!runsShadow()) {
                assertEquals(List.of(), report);
                return;
            }
            ShadowEvent event = report.getFirst();
            assertAll(
                    () -> assertEquals(Kind.FAILURE, event.kind()),
                    () -> assertEquals(TEN_BOOKS_AND_GIFT_CARD, event.input()),
                    () -> assertEquals(response, event.authoritative().response()),
                    () -> assertNull(event.shadow()),
                    () -> assertEquals("gift cards not supported yet", event.error()));
        }

        @Test
        @DisplayName("termin ważności zależy od chwili odczytu zegara i nie jest rozbieżnością")
        void timeDependentFieldIsNotAMismatch() {
            quotes.quote(THREE_BOOKS);
            List<Kind> expected = runsShadow() ? List.of(Kind.MATCH) : List.of();
            assertEquals(expected, report.stream().map(ShadowEvent::kind).toList());
        }
    }
}
