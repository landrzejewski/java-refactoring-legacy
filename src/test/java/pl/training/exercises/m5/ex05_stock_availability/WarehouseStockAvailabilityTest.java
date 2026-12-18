package pl.training.exercises.m5.ex05_stock_availability;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex05_stock_availability.solution.StockAvailability;
import pl.training.exercises.m5.ex05_stock_availability.solution.Warehouse;

@DisplayName("m5/ex05 solution kontrakt StockAvailability: Warehouse")
final class WarehouseStockAvailabilityTest extends StockAvailabilityContractTest {
    @Override
    protected StockAvailability withFourKeyboards() {
        Warehouse warehouse = new Warehouse("WAW-1", ReservationContractTest.CLOCK);
        warehouse.receive("KB-01", 4);
        return warehouse;
    }
}
