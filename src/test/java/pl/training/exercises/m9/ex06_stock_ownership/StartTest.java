package pl.training.exercises.m9.ex06_stock_ownership;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex06 start")
final class StartTest extends StockOwnershipContractTest {
    @Override
    protected StoreOperations newStore() {
        return new pl.training.exercises.m9.ex06_stock_ownership.start.StoreApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex06_stock_ownership.start";
    }

    // stan bazowy: tabelę stock zapisują zamówienia i zwroty, a czyta raport
    @Override
    protected Set<String> modulesKnowingStockTable() {
        return Set.of("orders", "reports", "returns");
    }
}
