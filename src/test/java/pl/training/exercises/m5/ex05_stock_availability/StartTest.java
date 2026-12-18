package pl.training.exercises.m5.ex05_stock_availability;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex05_stock_availability.start.StockReservationService;
import pl.training.exercises.m5.ex05_stock_availability.start.Warehouse;

@DisplayName("m5/ex05 start")
final class StartTest extends ReservationContractTest {
    private Warehouse warehouse;

    @Override
    protected ReservationOperations newService(Map<String, Integer> stock) {
        warehouse = new Warehouse("WAW-1", CLOCK);
        stock.forEach(warehouse::receive);
        return new StockReservationService(warehouse);
    }

    @Override
    protected int available(String sku) {
        return warehouse.available(sku);
    }
}
