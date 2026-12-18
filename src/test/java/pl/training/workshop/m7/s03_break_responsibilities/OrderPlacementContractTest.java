package pl.training.workshop.m7.s03_break_responsibilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Kontrakt składania zamówienia: wynik, skutki uboczne i ich kolejność. Podział odpowiedzialności nie może
 * zmienić ani kolejności skutków, ani granicy transakcji (slajd „Granice podziału odpowiedzialności”).
 * Wszystkie skutki trafiają do jednego {@link EventLog}, więc test widzi ich kolejność.
 */
abstract class OrderPlacementContractTest {
    private static final Map<String, BigDecimal> CATALOG = Map.of(
            "BOOK-1", new BigDecimal("89.00"),
            "CABLE-1", new BigDecimal("19.90"),
            "PHONE-1", new BigDecimal("1299.99"));

    private final EventLog log = new EventLog();
    private String outOfStockSku;
    private boolean storeDown;

    private final PriceList prices = sku -> {
        BigDecimal price = CATALOG.get(sku);
        if (price == null) {
            throw new IllegalArgumentException("unknown sku: " + sku);
        }
        return price;
    };

    private final Stock stock = new Stock() {
        @Override
        public void reserve(String sku, int quantity) {
            if (sku.equals(outOfStockSku)) {
                throw new IllegalStateException("out of stock: " + sku);
            }
            log.record("reserve " + sku + " " + quantity);
        }

        @Override
        public void release(String sku, int quantity) {
            log.record("release " + sku + " " + quantity);
        }
    };

    private final OrderStore orders = (email, total) -> {
        if (storeDown) {
            throw new IllegalStateException("database unavailable");
        }
        log.record("save " + email + " " + total);
    };

    private final Mailer mailer = (to, subject, body) -> log.record("mail " + to + " | " + subject + " | " + body);

    /** Hook wariantu: jak utworzyć {@code OrderPlacement} w danym kroku. */
    protected abstract OrderPlacing newPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer);

    private Confirmation place(OrderRequest request) {
        return newPlacement(prices, stock, orders, mailer).place(request);
    }

    private static OrderRequest request(String email, String coupon, RequestLine... lines) {
        return new OrderRequest(email, List.of(lines), coupon);
    }

    private static final OrderRequest BOOK_AND_CABLES = request("anna@example.com", "WIOSNA10",
            new RequestLine("BOOK-1", 1), new RequestLine("CABLE-1", 2));

    @Nested
    @DisplayName("udane zamówienie")
    class Success {
        @Test
        @DisplayName("potwierdzenie z kwotą po rabacie, skutki w kolejności: rezerwacje, zapis, wiadomość")
        void confirmationAndEffectsInOrder() {
            Confirmation confirmation = place(BOOK_AND_CABLES);
            assertEquals(new Confirmation(new BigDecimal("115.92")), confirmation);
            assertEquals(List.of(
                    "reserve BOOK-1 1",
                    "reserve CABLE-1 2",
                    "save anna@example.com 115.92",
                    "mail anna@example.com | Potwierdzenie zamówienia | Dziękujemy za zamówienie! Do zapłaty: 115.92 zł."
                            + " Oszczędzasz 12.88 zł z kodem WIOSNA10."), log.events());
        }

        @Test
        @DisplayName("bez kuponu wiadomość nie wspomina o oszczędności")
        void withoutCoupon() {
            place(request("bartek@example.com", null, new RequestLine("PHONE-1", 1)));
            assertEquals(List.of("mail bartek@example.com | Potwierdzenie zamówienia | Dziękujemy za zamówienie!"
                    + " Do zapłaty: 1299.99 zł."), log.eventsStartingWith("mail"));
        }

        /** Łapie: powtórzenie wiedzy po podziale - wiadomość licząca kwotę po swojemu (np. bez rabatu). */
        @Test
        @DisplayName("wiadomość pokazuje tę samą kwotę co potwierdzenie")
        void messageShowsTheConfirmedTotal() {
            Confirmation confirmation = place(BOOK_AND_CABLES);
            String mail = log.eventsStartingWith("mail").getFirst();
            assertTrue(mail.contains("Do zapłaty: " + confirmation.total() + " zł."), mail);
        }
    }

    @Nested
    @DisplayName("odrzucone żądanie")
    class Rejected {
        @Test
        @DisplayName("błędny e-mail: wyjątek i żadnych skutków")
        void invalidEmail() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> place(request("anna.example.com", null, new RequestLine("BOOK-1", 1))));
            assertEquals("invalid email: anna.example.com", error.getMessage());
            assertEquals(List.of(), log.events());
        }

        @Test
        @DisplayName("błędna ilość: wyjątek i żadnych skutków")
        void invalidQuantity() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> place(request("anna@example.com", null, new RequestLine("BOOK-1", 100))));
            assertEquals("invalid quantity for BOOK-1: 100", error.getMessage());
            assertEquals(List.of(), log.events());
        }

        /** Łapie: koordynator, który wysyła wiadomość (albo rezerwuje towar) przed udaną wyceną. */
        @Test
        @DisplayName("nieznany SKU: błąd wyceny, bez rezerwacji, zapisu i wiadomości")
        void unknownSkuStopsBeforeAnyEffect() {
            var error = assertThrows(IllegalArgumentException.class, () -> place(request("anna@example.com", null,
                    new RequestLine("BOOK-1", 1), new RequestLine("TABLET-9", 1))));
            assertEquals("unknown sku: TABLET-9", error.getMessage());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("transakcja: rezerwacja i zapis")
    class Transaction {
        /** Łapie: podział, który rozcina transakcję - np. zapis zamówienia przed rezerwacją w innej klasie. */
        @Test
        @DisplayName("brak towaru przy drugiej linii: pierwsza rezerwacja zwolniona, zamówienie niezapisane, bez wiadomości")
        void reservationFailureRollsBack() {
            outOfStockSku = "CABLE-1";
            assertThrows(IllegalStateException.class, () -> place(BOOK_AND_CABLES));
            assertEquals(List.of("reserve BOOK-1 1", "release BOOK-1 1"), log.events());
        }

        @Test
        @DisplayName("awaria zapisu: wszystkie rezerwacje zwolnione, bez wiadomości")
        void storeFailureRollsBack() {
            storeDown = true;
            assertThrows(IllegalStateException.class, () -> place(BOOK_AND_CABLES));
            assertEquals(List.of("reserve BOOK-1 1", "reserve CABLE-1 2", "release BOOK-1 1", "release CABLE-1 2"),
                    log.events());
        }
    }
}
