package pl.training.workshop.m9.s07_aggregate;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s07 start")
final class StartTest extends PurchaseOrderContractTest {
    @Override
    protected Purchasing newApp(Map<String, BigDecimal> prices, Map<String, Integer> stock, BeforeSave beforeSave) {
        return new pl.training.workshop.m9.s07_aggregate.start.PurchasingApp(prices, stock, beforeSave);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s07_aggregate.start";
    }
}
