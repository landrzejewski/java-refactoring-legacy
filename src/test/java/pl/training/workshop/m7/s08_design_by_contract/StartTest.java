package pl.training.workshop.m7.s08_design_by_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s08 start")
final class StartTest extends StockContractTest {
    @Override
    protected Stock newItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.start.StockItem(sku, available);
    }

    @Override
    protected PreorderStock newPreorderItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.start.PreorderStockItem(sku, available);
    }
}
