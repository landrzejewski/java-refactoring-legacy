package pl.training.exercises.m9.ex06_stock_ownership;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex06 solution")
final class SolutionTest extends StockOwnershipContractTest {
    @Override
    protected StoreOperations newStore() {
        return new pl.training.exercises.m9.ex06_stock_ownership.solution.StoreApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex06_stock_ownership.solution";
    }
}
