package pl.training.exercises.m2.ex04_stock_reservation;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

/** Rozwiązanie: przy punkcie końcowym zostaje okablowanie i walidacja żądania. Reszta - testy węższe. */
@DisplayName("m2/ex04 solution")
final class SolutionTest extends WarehouseEndpointTest {
    @Override
    protected WarehouseRequests newEndpoint(Path dataDir) {
        return new pl.training.exercises.m2.ex04_stock_reservation.solution.WarehouseEndpoint(dataDir);
    }
}
