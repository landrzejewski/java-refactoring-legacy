package pl.training.exercises.m3.ex02d_warehouse_service;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m3.ex02d_warehouse_service.start.PurchasingPlanner;
import pl.training.exercises.m3.ex02d_warehouse_service.start.ShopWarehouse;
import pl.training.exercises.m3.ex02d_warehouse_service.start.WarehouseService;

@DisplayName("m3/ex02d start")
final class StartTest extends WarehouseContractTest {
    @Override
    protected WarehouseDesk warehouse(Map<String, Integer> own, Map<String, Integer> partner) {
        return new ShopWarehouse(own, partner);
    }

    /** Gruby interfejs: dubler dla zakupów musi implementować cztery metody. Po refaktoryzacji zamień na lambdę. */
    @Override
    protected Purchasing plannerOver(List<String> lowStock) {
        WarehouseService stub = new WarehouseService() {
            @Override
            public void reserve(String sku, int quantity) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void release(String sku, int quantity) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<String> lowStock(int threshold) {
                return lowStock;
            }

            @Override
            public void receiveDelivery(String sku, int quantity) {
                throw new UnsupportedOperationException();
            }
        };
        return new PurchasingPlanner(List.of(stub));
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex02d_warehouse_service.start";
    }

    @Override
    protected int unsupportedOperations() {
        return 3;
    }
}
