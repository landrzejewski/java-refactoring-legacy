package pl.training.exercises.m6.ex08_stock_observer;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex08 start")
final class StartTest extends StockOperationsContractTest {
    @Override
    protected StockOperations newStock(StockRepository stock, PurchasingClient purchasing, StorefrontCache cache,
                                       Mailer mailer) {
        return new pl.training.exercises.m6.ex08_stock_observer.start.WarehouseAssembly(stock, purchasing, cache, mailer)
                .stockLevels();
    }
}
