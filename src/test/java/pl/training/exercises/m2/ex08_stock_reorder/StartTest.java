package pl.training.exercises.m2.ex08_stock_reorder;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex08 start")
final class StartTest extends ReorderContractTest {
    @Override
    protected ReorderJob newProductionJob() {
        return new pl.training.exercises.m2.ex08_stock_reorder.start.NightlyStockReorder();
    }
}
