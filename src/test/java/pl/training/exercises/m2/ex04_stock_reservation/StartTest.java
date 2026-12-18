package pl.training.exercises.m2.ex04_stock_reservation;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex04 start")
final class StartTest extends WarehouseSystemTest {
    @Override
    protected WarehouseRequests newEndpoint(Path dataDir) {
        return new pl.training.exercises.m2.ex04_stock_reservation.start.WarehouseEndpoint(dataDir);
    }
}
