package pl.training.exercises.m5.ex07_price_history;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex07_price_history.solution.PriceHistory;

@DisplayName("m5/ex07 solution")
final class SolutionTest extends PriceHistoryContractTest {
    @Override
    protected PriceHistoryView newHistory(String sku, PriceAudit audit) {
        return new PriceHistory(sku, audit);
    }
}
