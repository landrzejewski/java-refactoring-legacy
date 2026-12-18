package pl.training.workshop.m9.s07_aggregate;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s07 step1")
final class Step1Test extends PurchaseOrderContractTest {
    @Override
    protected Purchasing newApp(Map<String, BigDecimal> prices, Map<String, Integer> stock, BeforeSave beforeSave) {
        return new pl.training.workshop.m9.s07_aggregate.step1.PurchasingApp(prices, stock, beforeSave);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s07_aggregate.step1";
    }

    @Override
    protected boolean everyPathEnforcesInvariants() {
        return true;
    }
}
