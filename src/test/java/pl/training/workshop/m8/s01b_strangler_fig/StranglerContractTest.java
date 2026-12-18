package pl.training.workshop.m8.s01b_strangler_fig;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Kontrakt figowca dusiciela (slajd 8.1). Klienci widzą zawsze te same odpowiedzi, niezależnie od tego,
 * która obsługa je przygotowała. Różnicę między wariantami widać tylko w dzienniku dostępu wspólnej bazy:
 * hook {@link #expectedHandler(String)} mówi, kto obsługuje daną operację w danym kroku.
 */
abstract class StranglerContractTest {
    private final ShopDatabase db = new ShopDatabase();
    private ShopApi api;

    /** Hook wariantu: punkt wejścia {@code ShopApplication.api(db)}. */
    protected abstract ShopApi api(ShopDatabase db);

    /** Hook wariantu: która obsługa ({@code legacy} albo {@code orders-v2}) odpowiada na operację. */
    protected abstract String expectedHandler(String operation);

    /** Hook wariantu: pakiet wariantu, do sprawdzenia źródła punktu przechwycenia. */
    protected abstract String variantPackage();

    @BeforeEach
    void setUp() {
        db.addProduct("BOOK-1", "89.00");
        db.addProduct("CABLE-1", "19.90");
        api = api(db);
    }

    private String call(String operation, String... params) {
        return api.handle(Request.of(operation, params));
    }

    private String place(String sku, int quantity) {
        return call("placeOrder", "customer", "C1", "sku", sku, "qty", String.valueOf(quantity));
    }

    @Nested
    @DisplayName("format odpowiedzi jest kontraktem z klientami")
    class ResponseFormat {
        @Test
        @DisplayName("placeOrder: OK, numer i suma z dwoma miejscami po kropce")
        void placeOrderReturnsIdAndTotal() {
            assertEquals("OK ZAM-1 178.00", place("BOOK-1", 2));
        }

        @Test
        @DisplayName("ukryta reguła starego systemu: rabat 5% dopiero od 11 sztuk")
        void quantityDiscountFromElevenItems() {
            assertEquals("OK ZAM-1 890.00", place("BOOK-1", 10));
            assertEquals("OK ZAM-2 930.05", place("BOOK-1", 11));
            assertEquals("OK ZAM-3 226.86", place("CABLE-1", 12));
        }

        @Test
        @DisplayName("błędy placeOrder mają dotychczasowe komunikaty")
        void placeOrderErrors() {
            assertAll(
                    () -> assertEquals("ERR missing customer", call("placeOrder", "sku", "BOOK-1", "qty", "1")),
                    () -> assertEquals("ERR unknown product TV-1", place("TV-1", 1)),
                    () -> assertEquals("ERR empty order", place("BOOK-1", 0)));
        }

        @Test
        @DisplayName("orderStatus: numer;status;suma - także dla zamówienia z rabatem")
        void orderStatusFormat() {
            place("BOOK-1", 2);
            place("BOOK-1", 11);
            assertEquals("ZAM-1;NEW;178.00", call("orderStatus", "id", "ZAM-1"));
            assertEquals("ZAM-2;NEW;930.05", call("orderStatus", "id", "ZAM-2"));
            assertEquals("ERR unknown order ZAM-9", call("orderStatus", "id", "ZAM-9"));
        }

        @Test
        @DisplayName("nieznana operacja trafia do starego systemu i dostaje jego odpowiedź")
        void unknownOperation() {
            assertEquals("ERR unknown operation refund", call("refund", "id", "ZAM-1"));
        }
    }

    @Test
    @DisplayName("obie obsługi pracują na wspólnych danych: zamówienie złożone w jednej anuluje druga")
    void sharedDataBetweenHandlers() {
        place("BOOK-1", 2);
        assertEquals("OK", call("cancelOrder", "id", "ZAM-1"));
        assertEquals("ZAM-1;CANCELLED;178.00", call("orderStatus", "id", "ZAM-1"));
        assertEquals("ERR cannot cancel ZAM-1", call("cancelOrder", "id", "ZAM-1"));
    }

    @Test
    @DisplayName("każdą operację obsługuje ta obsługa, którą przewiduje plan migracji")
    void eachOperationServedByPlannedHandler() {
        place("BOOK-1", 1);
        call("orderStatus", "id", "ZAM-1");
        call("cancelOrder", "id", "ZAM-1");
        assertEquals(List.of(
                expectedHandler("placeOrder") + " placeOrder",
                expectedHandler("orderStatus") + " orderStatus",
                expectedHandler("cancelOrder") + " cancelOrder"), db.accessLog());
    }

    @Nested
    @DisplayName("punkt przechwycenia (od step1)")
    class Interception {
        private RoutedApi router() {
            assumeTrue(api instanceof RoutedApi, "punkt przechwycenia pojawia się w step1");
            return (RoutedApi) api;
        }

        @Test
        @DisplayName("tabela tras jest jawna i zgodna z planem migracji")
        void routeTableMatchesPlan() {
            Map<String, String> table = new LinkedHashMap<>();
            router().routes().forEach(route -> table.put(route.operation(), route.handler()));
            assertEquals(Map.of(
                    "placeOrder", expectedHandler("placeOrder"),
                    "orderStatus", expectedHandler("orderStatus"),
                    "cancelOrder", expectedHandler("cancelOrder")), table);
        }

        @Test
        @DisplayName("każda trasa ma właściciela i warunek usunięcia starej obsługi")
        void everyRouteHasOwnerAndRemovalCondition() {
            assertAll(router().routes().stream().map(route -> () -> {
                assertFalse(route.owner() == null || route.owner().isBlank(), "właściciel: " + route);
                assertFalse(route.removeWhen() == null || route.removeWhen().isBlank(), "warunek usunięcia: " + route);
            }));
        }

        @Test
        @DisplayName("wycofanie to przestawienie jednej trasy: placeOrder wraca do legacy z tą samą odpowiedzią")
        void rollbackIsOneRouteChange() {
            router().routeTo("placeOrder", "legacy");
            assertEquals("OK ZAM-1 178.00", place("BOOK-1", 2));
            assertEquals(List.of("legacy placeOrder"), db.accessLog());
        }

        @Test
        @DisplayName("punkt przechwycenia tylko kieruje ruchem: nie czyta parametrów, danych ani nie zwraca błędów biznesowych")
        void routerHoldsNoBusinessRules() {
            router();
            String source = Sources.read(Sources.dirOf(variantPackage()).resolve("ShopApiRouter.java"))
                    .replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
            assertAll(List.of("param(", "params(", "BigDecimal", "ShopDatabase", "OrderRow", "\"ERR").stream()
                    .map(fragment -> () -> assertFalse(source.contains(fragment),
                            "ShopApiRouter zawiera " + fragment + " - punkt przechwycenia staje się trzecim systemem")));
        }
    }
}
