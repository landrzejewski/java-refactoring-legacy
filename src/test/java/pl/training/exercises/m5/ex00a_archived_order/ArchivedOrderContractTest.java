package pl.training.exercises.m5.ex00a_archived_order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zamówienia bieżące, historyczne i ich klienci. Wspólne dla start (Twój kod) i solution.
 *
 * <p>Grupa „kontrakt zamówienia” to test kontraktowy: dla każdego obiektu, który system pozwala traktować jak
 * {@code Order}, woła {@code addLine} i {@code ShippingService.ship(Order)} przez typ bazowy.
 */
abstract class ArchivedOrderContractTest {
    private static final List<BigDecimal> LINES = List.of(new BigDecimal("59.90"), new BigDecimal("40.10"));

    private final EventLog log = new EventLog();
    private final Courier courier = (number, address) -> log.record("pickup " + number + " -> " + address);

    protected abstract FulfillmentOperations newFulfillment(Courier courier);

    protected abstract OrderOperations newOrder(String number, String address, List<BigDecimal> lineAmounts);

    protected abstract HistoricalOrder newArchivedOrder(String number, int year, List<BigDecimal> lineAmounts);

    /** {@code new ShippingService(courier).ship((Order) order)} - wywołanie przez typ bazowy. */
    protected abstract void ship(OrderOperations order, Courier courier);

    /** Znane naruszenie kontraktu zamówienia w wariancie (odpowiednik {@code @Disabled} z powodem) albo null. */
    protected String knownContractViolation() {
        return null;
    }

    private List<OrderOperations> everyOrderSubtype() {
        List<OrderOperations> orders = new ArrayList<>();
        orders.add(newOrder("ZAM-1", "Kraków, Długa 1", LINES));
        if (newArchivedOrder("H-2019-3", 2019, LINES) instanceof OrderOperations archivedAsOrder) {
            orders.add(archivedAsOrder);
        }
        return orders;
    }

    @Nested
    @DisplayName("zamówienie bieżące")
    class CurrentOrder {
        @Test
        @DisplayName("addLine zwiększa total o kwotę pozycji")
        void addLineIncreasesTotal() {
            OrderOperations order = newOrder("ZAM-1", "Kraków, Długa 1", LINES);
            order.addLine(new BigDecimal("9.99"));
            assertEquals(new BigDecimal("109.99"), order.total());
        }

        @Test
        @DisplayName("wysyłka zleca odbiór pod adres zamówienia")
        void shippingCallsCourier() {
            OrderOperations order = newOrder("ZAM-1", "Kraków, Długa 1", LINES);
            ship(order, courier);
            assertTrue(order.isShipped());
            assertEquals(List.of("pickup ZAM-1 -> Kraków, Długa 1"), log.events());
        }

        @Test
        @DisplayName("po wysyłce nie można dodać pozycji")
        void noLinesAfterShipping() {
            OrderOperations order = newOrder("ZAM-1", "Kraków, Długa 1", LINES);
            ship(order, courier);
            var error = assertThrows(IllegalStateException.class, () -> order.addLine(BigDecimal.ONE));
            assertEquals("order ZAM-1 already shipped", error.getMessage());
        }
    }

    @Nested
    @DisplayName("zamówienia historyczne")
    class History {
        @Test
        @DisplayName("przychód roku liczy tylko zamówienia historyczne z tego roku")
        void revenueCountsOnlyHistoryOfThatYear() {
            FulfillmentOperations fulfillment = newFulfillment(courier);
            fulfillment.place("ZAM-1", "Kraków, Długa 1", LINES);
            fulfillment.importHistorical("H-2019-3", 2019, LINES);
            fulfillment.importHistorical("H-2020-1", 2020, List.of(new BigDecimal("5.00")));
            assertEquals(new BigDecimal("100.00"), fulfillment.revenue(2019));
        }

        /** Łapie usunięcie {@code instanceof} z {@code shipAll}, zanim historia opuści wspólną listę zamówień. */
        @Test
        @DisplayName("shipAll pomija zamówienia historyczne i już wysłane")
        void shipAllSkipsHistory() {
            FulfillmentOperations fulfillment = newFulfillment(courier);
            fulfillment.place("ZAM-1", "Kraków, Długa 1", LINES);
            fulfillment.importHistorical("H-2019-3", 2019, LINES);
            fulfillment.place("ZAM-2", "Gdańsk, Morska 5", LINES);
            assertEquals(2, fulfillment.shipAll());
            assertEquals(0, fulfillment.shipAll());
            assertEquals(List.of("pickup ZAM-1 -> Kraków, Długa 1", "pickup ZAM-2 -> Gdańsk, Morska 5"), log.events());
        }

        @Test
        @DisplayName("zamówienie historyczne przekazane jako Order: odrzucone dopiero w czasie działania")
        void historicalPassedAsOrderIsRejectedOnlyAtRuntime() {
            HistoricalOrder archived = newArchivedOrder("H-2019-3", 2019, LINES);
            assumeTrue(archived instanceof OrderOperations, "ArchivedOrder nie jest już zamówieniem");
            var error = assertThrows(IllegalArgumentException.class, () -> ship((OrderOperations) archived, courier));
            assertEquals("archived order H-2019-3 cannot be shipped", error.getMessage());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("kontrakt zamówienia dla każdego podtypu (Liskov)")
    class OrderContract {
        @Test
        @DisplayName("addLine przez typ bazowy działa dla każdego podtypu")
        void addLineWorksForEverySubtype() {
            assumeTrue(knownContractViolation() == null, knownContractViolation());
            for (OrderOperations order : everyOrderSubtype()) {
                BigDecimal before = order.total();
                order.addLine(new BigDecimal("1.00"));
                assertEquals(before.add(new BigDecimal("1.00")), order.total(), order.number());
            }
        }

        @Test
        @DisplayName("każdy podtyp da się wysłać przez ShippingService.ship(Order)")
        void everySubtypeCanBeShipped() {
            assumeTrue(knownContractViolation() == null, knownContractViolation());
            for (OrderOperations order : everyOrderSubtype()) {
                ship(order, courier);
                assertTrue(order.isShipped(), order.number());
            }
        }
    }
}
