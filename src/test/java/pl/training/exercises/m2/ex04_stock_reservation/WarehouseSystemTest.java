package pl.training.exercises.m2.ex04_stock_reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Scenariusze szerokie przez pliki - pierwsza siatka bezpieczeństwa dla start. W rozwiązaniu przejmują je
 * testy jednostkowe reguły ({@code SolutionReservationRulesTest}) i integracyjne pliku
 * ({@code SolutionStockFileTest}), a {@code SolutionTest} dziedziczy już tylko {@link WarehouseEndpointTest}.
 */
abstract class WarehouseSystemTest extends WarehouseEndpointTest {
    @Test
    @DisplayName("za mało towaru: ERR insufficient stock z dostępną liczbą")
    void insufficientStock() {
        assertEquals("ERR insufficient stock C-300 (3)", endpoint().handle("RESERVE;C-300;4"));
    }

    @Test
    @DisplayName("rezerwacja całego stanu: OK, zostaje 0 i alert niskiego stanu")
    void wholeStock() throws IOException {
        assertEquals("OK RES-1 0", endpoint().handle("RESERVE;C-300;3"));
        assertEquals(List.of("LOW C-300 0"), file("alerts.log"));
    }

    @Test
    @DisplayName("próg alertu: zostaje 5 - bez alertu, zostaje 4 - alert")
    void lowStockBoundary() throws IOException {
        WarehouseRequests endpoint = endpoint();
        endpoint.handle("RESERVE;A-100;7");
        assertFalse(Files.exists(dataDir.resolve("alerts.log")));
        endpoint.handle("RESERVE;A-100;1");
        assertEquals(List.of("LOW A-100 4"), file("alerts.log"));
    }

    @Test
    @DisplayName("kolejne rezerwacje: RES-1, RES-2, kolejność wierszy w stock.csv bez zmian")
    void consecutiveReservations() throws IOException {
        WarehouseRequests endpoint = endpoint();
        endpoint.handle("RESERVE;D-400;10");
        assertEquals("OK RES-2 2", endpoint.handle("RESERVE;B-200;4"));
        assertEquals(List.of("sku;available", "C-300;3", "A-100;12", "B-200;2", "D-400;30"), file("stock.csv"));
        assertEquals(List.of("RES-1;D-400;10", "RES-2;B-200;4"), file("reservations.log"));
    }
}
