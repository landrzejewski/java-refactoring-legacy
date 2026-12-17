package pl.training.exercises.m5.ex03_warehouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie magazynu. Te same testy uruchamia {@link WarehouseTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link WarehouseService} i {@link DeliveryLine}.
 */
abstract class WarehouseContract {

    private WarehouseService warehouse;

    protected abstract WarehouseService warehouse();

    @BeforeEach
    void setUp() {
        warehouse = warehouse();
    }

    @Test
    void receiptsAndIssuesChangeBalance() {
        warehouse.receive("A-100", 10);
        warehouse.issue("A-100", 3);
        warehouse.receive("A-100", 5);

        assertEquals(12, warehouse.balance("A-100"));
        assertEquals(0, warehouse.balance("B-200"));
    }

    @Test
    void wholeStockCanBeIssued() {
        warehouse.receive("A-100", 7);

        warehouse.issue("A-100", 7);

        assertEquals(0, warehouse.balance("A-100"));
    }

    @Test
    void issuingMoreThanBalanceIsRejectedAndChangesNothing() {
        warehouse.receive("A-100", 7);

        assertThrows(IllegalStateException.class, () -> warehouse.issue("A-100", 8));
        assertThrows(IllegalStateException.class, () -> warehouse.issue("B-200", 1));
        assertEquals(7, warehouse.balance("A-100"));
        assertEquals("Karta A-100\n+7\nStan: 7\n", warehouse.stockCard("A-100"));
    }

    @ParameterizedTest(name = "ilość {0} jest odrzucana")
    @ValueSource(ints = {0, -4})
    void nonPositiveQuantityIsRejected(int quantity) {
        warehouse.receive("A-100", 10);

        assertThrows(IllegalArgumentException.class, () -> warehouse.receive("A-100", quantity));
        assertThrows(IllegalArgumentException.class, () -> warehouse.issue("A-100", quantity));
        assertEquals(10, warehouse.balance("A-100"));
    }

    @Test
    void deliveryAddsEveryLineOnce() {
        warehouse.receive("A-100", 1);

        warehouse.receiveDelivery(List.of(
                new DeliveryLine("A-100", 10),
                new DeliveryLine("B-200", 4),
                new DeliveryLine("A-100", 5)));

        assertEquals(16, warehouse.balance("A-100"));
        assertEquals(4, warehouse.balance("B-200"));
        assertEquals("Karta A-100\n+1\n+10\n+5\nStan: 16\n", warehouse.stockCard("A-100"));
    }

    @Test
    void deliveryWithInvalidLineIsRejectedAsAWhole() {
        assertThrows(IllegalArgumentException.class, () -> warehouse.receiveDelivery(List.of(
                new DeliveryLine("A-100", 10),
                new DeliveryLine("B-200", 0))));

        assertEquals(0, warehouse.balance("A-100"));
        assertEquals("Karta A-100\nStan: 0\n", warehouse.stockCard("A-100"));
    }

    @Test
    void emptyDeliveryChangesNothing() {
        warehouse.receiveDelivery(List.of());

        assertEquals("Niski stan: brak", warehouse.lowStockReport(100));
    }

    @Test
    void cancelLastRevertsLatestMovementOnly() {
        warehouse.receive("A-100", 10);
        warehouse.issue("A-100", 4);

        warehouse.cancelLast();

        assertEquals(10, warehouse.balance("A-100"));
        assertEquals("Karta A-100\n+10\nStan: 10\n", warehouse.stockCard("A-100"));
    }

    @Test
    void cancelLastAfterDeliveryRevertsItsLastLine() {
        warehouse.receiveDelivery(List.of(new DeliveryLine("A-100", 10), new DeliveryLine("B-200", 4)));

        warehouse.cancelLast();

        assertEquals(10, warehouse.balance("A-100"));
        assertEquals(0, warehouse.balance("B-200"));
    }

    @Test
    void cancellingEverythingLeavesEmptyRegisterAndThenFails() {
        warehouse.receive("A-100", 10);
        warehouse.receive("A-100", 2);

        warehouse.cancelLast();
        warehouse.cancelLast();

        assertEquals(0, warehouse.balance("A-100"));
        assertThrows(IllegalStateException.class, () -> warehouse.cancelLast());
    }

    @Test
    void cancelOnEmptyRegisterIsRejected() {
        assertThrows(IllegalStateException.class, () -> warehouse.cancelLast());
    }

    @Test
    void stockCardListsOnlyMovementsOfGivenSkuInOrder() {
        warehouse.receive("A-100", 10);
        warehouse.receive("B-200", 3);
        warehouse.issue("A-100", 6);
        warehouse.receive("A-100", 1);

        assertEquals("""
                Karta A-100
                +10
                -6
                +1
                Stan: 5
                """, warehouse.stockCard("A-100"));
        assertEquals("Karta C-300\nStan: 0\n", warehouse.stockCard("C-300"));
    }

    @ParameterizedTest(name = "próg {0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "1 | Niski stan: C-300 (0)",
            "5 | Niski stan: C-300 (0)",
            "6 | Niski stan: B-200 (5), C-300 (0)",
            "13 | Niski stan: A-100 (12), B-200 (5), C-300 (0)",
            "0 | Niski stan: brak"})
    void lowStockListsSkusBelowThresholdSortedBySku(int threshold, String expected) {
        warehouse.receive("C-300", 2);
        warehouse.receive("A-100", 12);
        warehouse.receive("B-200", 5);
        warehouse.issue("C-300", 2);

        assertEquals(expected, warehouse.lowStockReport(threshold));
    }
}
