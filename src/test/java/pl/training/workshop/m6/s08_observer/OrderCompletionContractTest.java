package pl.training.workshop.m6.s08_observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Skutki realizacji zamówienia: co, z jakimi danymi i w jakiej kolejności. Semantyka powiadomień musi zostać
 * taka jak przy wywołaniach zapisanych na sztywno: ta sama kolejność, ten sam wątek, a wyjątek zatrzymuje
 * pozostałych odbiorców. Każdy wariant sceny dziedziczy te same testy.
 */
abstract class OrderCompletionContractTest {
    private final EventLog log = new EventLog();
    private boolean mailDown;
    private boolean warehouseDown;

    private final OrderRepository repository =
            order -> log.record("save " + order.id() + (order.completed() ? " COMPLETED" : " NEW"));
    private final Mailer mailer = (to, text) -> {
        if (mailDown) {
            throw new IllegalStateException("mail server unavailable");
        }
        log.record("mail " + to + ": " + text);
    };
    private final Warehouse warehouse = reservationId -> {
        if (warehouseDown) {
            throw new IllegalStateException("warehouse unavailable");
        }
        log.record("release " + reservationId);
    };
    private final LoyaltyProgram loyalty = (customerId, amount) -> log.record("points " + customerId + " " + amount);

    /** Hook wariantu: realizacja zamówienia złożona przez korzeń kompozycji {@code ShopAssembly} danego kroku. */
    protected abstract OrderCompletion newCompletion(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                                     LoyaltyProgram loyalty);

    private OrderCompletion completion() {
        return newCompletion(repository, mailer, warehouse, loyalty);
    }

    private static Order annasOrder() {
        return new Order("Z1", "C1", "anna@example.com", "R-77", new BigDecimal("123.00"));
    }

    @Nested
    @DisplayName("skutki i ich kolejność")
    class Effects {
        /** Łapie rejestrację obserwatorów w innej kolejności niż dotychczasowe wywołania i powiadamianie asynchroniczne. */
        @Test
        @DisplayName("zapis, mail, zwolnienie rezerwacji, punkty - w tej kolejności")
        void effectsInLegacyOrder() {
            completion().complete(annasOrder());
            assertEquals(List.of(
                    "save Z1 COMPLETED",
                    "mail anna@example.com: Zamówienie Z1 zrealizowane",
                    "release R-77",
                    "points C1 123.00"), log.events());
        }

        /**
         * Rekord zdarzenia ma pięć pól, z czego cztery to {@code String}. Łapie zamianę miejscami identyfikatora
         * klienta i adresu e-mail (albo rezerwacji i zamówienia) przy tworzeniu zdarzenia.
         */
        @Test
        @DisplayName("odbiorcy dostają właściwe dane zamówienia")
        void listenersReceiveOrderData() {
            completion().complete(new Order("Z2", "C7", "biuro@firma.example", "R-88", new BigDecimal("250.00")));
            assertEquals(List.of(
                    "save Z2 COMPLETED",
                    "mail biuro@firma.example: Zamówienie Z2 zrealizowane",
                    "release R-88",
                    "points C7 250.00"), log.events());
        }
    }

    @Nested
    @DisplayName("błędy odbiorców")
    class Failures {
        /**
         * Wyjątek jednego odbiorcy przerywa powiadamianie następnych, jak wcześniej przerywał kolejne wywołania.
         * Łapie pętlę z {@code try/catch} wokół obserwatora: kontynuowanie po błędzie to zmiana zachowania.
         */
        @Test
        @DisplayName("awaria poczty: zamówienie zapisane, magazyn i lojalność nie wywołane, wyjątek dociera do klienta")
        void mailFailureStopsRemainingListeners() {
            mailDown = true;
            var error = assertThrows(IllegalStateException.class, () -> completion().complete(annasOrder()));
            assertEquals("mail server unavailable", error.getMessage());
            assertEquals(List.of("save Z1 COMPLETED"), log.events());
        }

        @Test
        @DisplayName("awaria magazynu: mail wysłany, punkty nie naliczone")
        void warehouseFailureStopsLoyalty() {
            warehouseDown = true;
            assertThrows(IllegalStateException.class, () -> completion().complete(annasOrder()));
            assertEquals(List.of("save Z1 COMPLETED", "mail anna@example.com: Zamówienie Z1 zrealizowane"),
                    log.events());
        }
    }
}
