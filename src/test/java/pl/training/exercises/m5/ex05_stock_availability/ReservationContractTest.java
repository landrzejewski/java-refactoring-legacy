package pl.training.exercises.m5.ex05_stock_availability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Rezerwacja „wszystko albo nic”. Wspólne dla start (Twój kod) i solution; magazyn to prawdziwy {@code Warehouse}. */
abstract class ReservationContractTest {
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T09:00:00Z"), ZoneOffset.UTC);

    /** Hook: magazyn z podanymi stanami i serwis rezerwacji na nim. */
    protected abstract ReservationOperations newService(Map<String, Integer> stock);

    /** Hook: ile sztuk SKU zostało w magazynie utworzonym w {@link #newService}. */
    protected abstract int available(String sku);

    @Test
    void reservesAllLinesWhenEverythingIsAvailable() {
        ReservationOperations service = newService(Map.of("KB-01", 5, "MS-02", 2));
        ReservationResult result = service.reserve("ZAM-1", List.of(new ReservationLine("KB-01", 3), new ReservationLine("MS-02", 2)));
        assertEquals(new ReservationResult(true, List.of()), result);
        assertEquals(2, available("KB-01"));
        assertEquals(0, available("MS-02"));
    }

    /** Łapie rezerwowanie pozycji po kolei i przerwanie na pierwszym braku: pierwsza pozycja zostałaby zarezerwowana. */
    @Test
    void reservesNothingWhenAnyLineIsMissing() {
        ReservationOperations service = newService(Map.of("KB-01", 5, "MS-02", 1));
        ReservationResult result = service.reserve("ZAM-1", List.of(new ReservationLine("KB-01", 3), new ReservationLine("MS-02", 2)));
        assertEquals(new ReservationResult(false, List.of("MS-02")), result);
        assertEquals(5, available("KB-01"));
        assertEquals(1, available("MS-02"));
    }

    @Test
    void reportsAllMissingSkusInLineOrder() {
        ReservationOperations service = newService(Map.of("KB-01", 1));
        ReservationResult result = service.reserve("ZAM-1",
                List.of(new ReservationLine("XX-9", 1), new ReservationLine("KB-01", 1), new ReservationLine("MS-02", 1)));
        assertEquals(new ReservationResult(false, List.of("XX-9", "MS-02")), result);
    }

    /** Granica: dokładnie tyle, ile jest, można zarezerwować ({@code >=}, nie {@code >}). */
    @Test
    void exactlyAvailableQuantityCanBeReserved() {
        ReservationOperations service = newService(Map.of("KB-01", 3));
        assertEquals(new ReservationResult(true, List.of()), service.reserve("ZAM-1", List.of(new ReservationLine("KB-01", 3))));
    }
}
