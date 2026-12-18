package pl.training.exercises.m2.ex04_stock_reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Testy, które zostają przy punkcie końcowym także po refaktoryzacji: okablowanie przez prawdziwe pliki
 * i walidacja żądania, którą zna tylko punkt końcowy.
 */
@Tag("system")
abstract class WarehouseEndpointTest {
    static final List<String> STOCK = List.of("sku;available", "C-300;3", "A-100;12", "B-200;6", "D-400;40");

    @TempDir
    Path dataDir;

    protected abstract WarehouseRequests newEndpoint(Path dataDir);

    @BeforeEach
    void writeStock() throws IOException {
        Files.write(dataDir.resolve("stock.csv"), STOCK);
    }

    protected WarehouseRequests endpoint() {
        return newEndpoint(dataDir);
    }

    protected List<String> file(String name) throws IOException {
        return Files.readAllLines(dataDir.resolve(name));
    }

    @Test
    @DisplayName("okablowanie: odpowiedź, nowy stan w stock.csv, wpis w reservations.log")
    void reservationUpdatesFiles() throws IOException {
        assertEquals("OK RES-1 9", endpoint().handle("RESERVE;A-100;3"));
        assertEquals(List.of("sku;available", "C-300;3", "A-100;9", "B-200;6", "D-400;40"), file("stock.csv"));
        assertEquals(List.of("RES-1;A-100;3"), file("reservations.log"));
        assertFalse(Files.exists(dataDir.resolve("alerts.log")));
    }

    @Test
    @DisplayName("walidacja: ERR bad request, ERR bad quantity (0 i ujemne), ERR unknown sku")
    void requestValidation() {
        WarehouseRequests endpoint = endpoint();
        assertEquals("ERR bad request", endpoint.handle("RESERVE;A-100"));
        assertEquals("ERR bad request", endpoint.handle("RELEASE;A-100;1"));
        assertEquals("ERR bad quantity", endpoint.handle("RESERVE;A-100;0"));
        assertEquals("ERR bad quantity", endpoint.handle("RESERVE;A-100;-2"));
        assertEquals("ERR unknown sku Z-999", endpoint.handle("RESERVE;Z-999;1"));
    }

    @Test
    @DisplayName("odrzucona rezerwacja (nieznany towar, za mało towaru) nie zmienia pliku stanów")
    void rejectedReservationChangesNothing() throws IOException {
        WarehouseRequests endpoint = endpoint();
        endpoint.handle("RESERVE;Z-999;1");
        endpoint.handle("RESERVE;C-300;4");
        assertEquals(STOCK, file("stock.csv"));
        assertFalse(Files.exists(dataDir.resolve("reservations.log")));
    }
}
