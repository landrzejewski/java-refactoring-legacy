package pl.training.exercises.m5.ex10_shipping_rule;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex10_shipping_rule.start.FuelRule;
import pl.training.exercises.m5.ex10_shipping_rule.start.OversizeParcelRule;
import pl.training.exercises.m5.ex10_shipping_rule.start.PalletLiftRule;
import pl.training.exercises.m5.ex10_shipping_rule.start.RuleCatalog;

@DisplayName("m5/ex10 start")
final class StartTest extends ShippingRuleContractTest {
    @Override
    protected SurchargeCatalog newCatalogWithAllRules() {
        RuleCatalog catalog = new RuleCatalog();
        catalog.register(new OversizeParcelRule());
        catalog.register(new PalletLiftRule());
        catalog.register(new FuelRule());
        return catalog;
    }

    @Override
    protected Class<?> oversizeParcelRuleType() {
        return OversizeParcelRule.class;
    }

    @Override
    protected Class<?> fuelRuleType() {
        return FuelRule.class;
    }
}
