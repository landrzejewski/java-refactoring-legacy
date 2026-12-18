package pl.training.exercises.m5.ex07_price_history;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex07_price_history.start.PriceHistory;

@DisplayName("m5/ex07 start")
final class StartTest extends PriceHistoryContractTest {
    @Override
    protected PriceHistoryView newHistory(String sku, PriceAudit audit) {
        return new PriceHistory(sku, audit);
    }
}
