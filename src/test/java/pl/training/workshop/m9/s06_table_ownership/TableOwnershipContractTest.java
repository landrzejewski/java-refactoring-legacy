package pl.training.workshop.m9.s06_table_ownership;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt sceny m9/s06: zachowanie sklepu jest identyczne w każdym wariancie, a testy w {@link Ownership}
 * pokazują, jak zmienia się własność tabel. Stan bazowy zapadki podaje podklasa wariantu.
 */
abstract class TableOwnershipContractTest {
    private ShopOperations shop;

    /** Hook wariantu: nowy sklep ({@code new ShopApp()} z pakietu kroku). */
    protected abstract ShopOperations newShop();

    /** Hook wariantu: pakiet wariantu, np. {@code pl.training.workshop.m9.s06_table_ownership.step2}. */
    protected abstract String variantPackage();

    /** Stan bazowy: moduły, które znają cudzą tabelę ({@code "moduł -> tabela"}). Docelowo pusty. */
    protected Set<String> foreignTables() {
        return Set.of();
    }

    /** Zależności między modułami widoczne w kodzie (importy). */
    protected Set<String> codeDependencies() {
        return Set.of("loyalty -> orders", "orders -> loyalty", "reports -> loyalty", "reports -> orders");
    }

    /** Czy raport zna wewnętrzne kody statusów zamówień ({@code "N"}, {@code "P"}, {@code "L"}). */
    protected boolean reportsKnowStatusCodes() {
        return false;
    }

    @BeforeEach
    void newShopInstance() {
        shop = newShop();
    }

    @Nested
    @DisplayName("płatność kartą i punkty")
    class CardPayment {
        @Test
        @DisplayName("zamówienia dostają kolejne numery")
        void ordersAreNumbered() {
            assertEquals("O-1", shop.placeOrder("C1", new BigDecimal("10.00")));
            assertEquals("O-2", shop.placeOrder("C2", new BigDecimal("20.00")));
        }

        /** Pułapka przy przenoszeniu reguły do lojalności: {@code setScale(0, HALF_UP)} da 10 punktów za 99,99 zł. */
        @Test
        @DisplayName("1 punkt za każde pełne 10 zł: 99,99 zł daje 9, 100 zł daje 10")
        void pointsForEveryFullTenZloty() {
            shop.payByCard(shop.placeOrder("C1", new BigDecimal("99.99")));
            assertEquals(9, shop.pointsOf("C1"));
            shop.payByCard(shop.placeOrder("C1", new BigDecimal("100.00")));
            assertEquals(19, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("ponowna płatność jest odrzucona i nie dodaje punktów")
        void secondPaymentIsRejected() {
            String order = shop.placeOrder("C1", new BigDecimal("100.00"));
            shop.payByCard(order);
            var error = assertThrows(IllegalStateException.class, () -> shop.payByCard(order));
            assertEquals("order O-1 is not new", error.getMessage());
            assertEquals(10, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("nieznane zamówienie: IllegalArgumentException")
        void unknownOrderIsRejected() {
            var error = assertThrows(IllegalArgumentException.class, () -> shop.payByCard("O-9"));
            assertEquals("unknown order O-9", error.getMessage());
        }
    }

    @Nested
    @DisplayName("płatność punktami")
    class PointsPayment {
        @Test
        @DisplayName("koszt to 10 punktów za złotówkę; za płatność punktami nie ma nowych punktów")
        void paysWithPoints() {
            shop.grantPoints("C1", 500);
            shop.payWithPoints(shop.placeOrder("C1", new BigDecimal("12.00")));
            assertEquals(380, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("koszt w punktach jest zaokrąglany w górę (12,05 zł = 121 punktów)")
        void costIsRoundedUp() {
            shop.grantPoints("C1", 121);
            shop.payWithPoints(shop.placeOrder("C1", new BigDecimal("12.05")));
            assertEquals(0, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("za mało punktów: błąd, saldo i status bez zmian")
        void notEnoughPoints() {
            shop.grantPoints("C1", 100);
            String order = shop.placeOrder("C1", new BigDecimal("12.00"));
            var error = assertThrows(IllegalStateException.class, () -> shop.payWithPoints(order));
            assertEquals("not enough points: 100 < 120", error.getMessage());
            assertEquals(100, shop.pointsOf("C1"));
            assertTrue(shop.salesReport().contains("O-1;C1;NEW;12.00"), shop.salesReport());
        }

        /**
         * Pułapka przy kroku 1: „status zamówienia sprawdzi i tak {@code markPaidWithPoints}”. Bez sprawdzenia
         * statusu przed punktami klient bez punktów dostanie „not enough points”, a klient z punktami straci je
         * przed wyjątkiem z modułu zamówień.
         */
        @Test
        @DisplayName("opłaconego zamówienia nie da się opłacić punktami: status sprawdzany przed punktami")
        void paidOrderIsRejectedBeforePointsAreChecked() {
            String order = shop.placeOrder("C1", new BigDecimal("100.00"));
            shop.payByCard(order);
            var error = assertThrows(IllegalStateException.class, () -> shop.payWithPoints(order));
            assertEquals("order O-1 is not new", error.getMessage());

            shop.grantPoints("C1", 1000);
            assertThrows(IllegalStateException.class, () -> shop.payWithPoints(order));
            assertEquals(1010, shop.pointsOf("C1"));
        }
    }

    @Nested
    @DisplayName("raport sprzedaży")
    class Report {
        @Test
        @DisplayName("raport pokazuje status, kwotę i saldo punktów klienta oraz sumę opłaconych")
        void reportJoinsOrdersWithPoints() {
            shop.grantPoints("C2", 500);
            shop.payByCard(shop.placeOrder("C1", new BigDecimal("100.00")));
            shop.payWithPoints(shop.placeOrder("C2", new BigDecimal("12.00")));
            shop.placeOrder("C3", new BigDecimal("50.00"));

            assertEquals("""
                    RAPORT SPRZEDAŻY
                    O-1;C1;PAID;100.00;punkty klienta=10
                    O-2;C2;PAID_WITH_POINTS;12.00;punkty klienta=380
                    O-3;C3;NEW;50.00;punkty klienta=0
                    opłacone razem: 112.00
                    """, shop.salesReport());
        }
    }

    @Nested
    @DisplayName("własność tabel (zapadka)")
    class Ownership {
        @Test
        @DisplayName("cudzą tabelę zna coraz mniej modułów; docelowo tylko właściciel zna swoją tabelę")
        void onlyOwnerKnowsItsTable() {
            Ratchet.check(TableAccess.foreignTables(variantPackage()), foreignTables());
        }

        @Test
        @DisplayName("raport nie zna wewnętrznych kodów statusów zamówień")
        void reportDoesNotKnowStatusCodes() {
            assertEquals(reportsKnowStatusCodes(),
                    TableAccess.contains(variantPackage() + ".reports", Set.of("\"N\"", "\"P\"", "\"L\"")));
        }

        /**
         * W start analiza importów nie widzi żadnej zależności, choć moduły są sprzężone przez tabele.
         * Po kroku 1 zależność przenosi się z bazy do kodu, gdzie widać ją w importach - razem z cyklem
         * orders &lt;-&gt; loyalty, który usuwają dopiero zdarzenia (m9/s08).
         */
        @Test
        @DisplayName("zależności między modułami są widoczne w kodzie")
        void dependenciesAreVisibleInCode() {
            assertEquals(codeDependencies(), SourceDependencies.ofPackage(variantPackage()).dependencies());
        }

        @Test
        @DisplayName("moduły korzystają tylko z wejścia i modelu opublikowanego innych modułów (odwołania przez id)")
        void modulesUseOnlyPublishedTypes() {
            var allowed = Map.of(
                    "orders", Set.of("loyalty.LoyaltyService"),
                    "loyalty", Set.of("orders.OrderService", "orders.OrderSummary", "orders.OrderStatus"),
                    "reports", Set.of("orders.OrderService", "orders.OrderSummary", "orders.OrderStatus",
                            "loyalty.LoyaltyService"));
            assertEquals(Set.of(), SourceDependencies.ofPackage(variantPackage()).typeViolations(allowed));
        }
    }
}
