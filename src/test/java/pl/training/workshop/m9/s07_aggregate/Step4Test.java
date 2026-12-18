package pl.training.workshop.m9.s07_aggregate;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s07 step4")
final class Step4Test extends PurchaseOrderContractTest {
    @Override
    protected Purchasing newApp(Map<String, BigDecimal> prices, Map<String, Integer> stock, BeforeSave beforeSave) {
        return new pl.training.workshop.m9.s07_aggregate.step4.PurchasingApp(prices, stock, beforeSave);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s07_aggregate.step4";
    }

    @Override
    protected boolean everyPathEnforcesInvariants() {
        return true;
    }

    @Override
    protected boolean rootIsOnlyEntry() {
        return true;
    }

    @Override
    protected boolean stockIsSeparateAggregate() {
        return true;
    }

    @Override
    protected boolean detectsConcurrentModification() {
        return true;
    }
}
