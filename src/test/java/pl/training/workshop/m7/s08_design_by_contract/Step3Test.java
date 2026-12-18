package pl.training.workshop.m7.s08_design_by_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s08 step3")
final class Step3Test extends StockContractTest {
    @Override
    protected Stock newItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step3.StockItem(sku, available);
    }

    @Override
    protected PreorderStock newPreorderItem(String sku, int available) {
        return new pl.training.workshop.m7.s08_design_by_contract.step3.PreorderStockItem(sku, available);
    }

    @Override
    protected boolean checksPreconditions() {
        return true;
    }

    @Override
    protected boolean reportsInsufficientStock() {
        return true;
    }
}
