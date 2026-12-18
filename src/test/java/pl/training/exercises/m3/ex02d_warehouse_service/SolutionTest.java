package pl.training.exercises.m3.ex02d_warehouse_service;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m3.ex02d_warehouse_service.solution.PurchasingPlanner;
import pl.training.exercises.m3.ex02d_warehouse_service.solution.ShopWarehouse;
import pl.training.exercises.m3.ex02d_warehouse_service.solution.StockLevels;

@DisplayName("m3/ex02d solution")
final class SolutionTest extends WarehouseContractTest {
    @Override
    protected WarehouseDesk warehouse(Map<String, Integer> own, Map<String, Integer> partner) {
        return new ShopWarehouse(own, partner);
    }

    /** Interfejs roli: dubler to jednometodowa lambda. */
    @Override
    protected Purchasing plannerOver(List<String> lowStock) {
        StockLevels stub = threshold -> lowStock;
        return new PurchasingPlanner(List.of(stub));
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex02d_warehouse_service.solution";
    }

    @Override
    protected int unsupportedOperations() {
        return 0;
    }
}
