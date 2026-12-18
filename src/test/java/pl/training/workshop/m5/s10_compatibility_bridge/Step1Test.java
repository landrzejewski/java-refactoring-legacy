package pl.training.workshop.m5.s10_compatibility_bridge;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s10_compatibility_bridge.step1.BlackFridayRule;
import pl.training.workshop.m5.s10_compatibility_bridge.step1.DiscountRuleRegistry;
import pl.training.workshop.m5.s10_compatibility_bridge.step1.LoyaltyRule;
import pl.training.workshop.m5.s10_compatibility_bridge.step1.PromoModule;
import pl.training.workshop.m5.s10_compatibility_bridge.step1.WholesaleRule;

@DisplayName("m5/s10 step1")
final class Step1Test extends DiscountRuleContractTest {
    @Override
    protected DiscountCatalog newCatalogWithAllRules() {
        DiscountRuleRegistry registry = new DiscountRuleRegistry();
        registry.register(new WholesaleRule());
        registry.register(new LoyaltyRule());
        new PromoModule().install(registry);
        return registry;
    }

    @Override
    protected Class<?> wholesaleRuleType() {
        return WholesaleRule.class;
    }

    @Override
    protected Class<?> blackFridayRuleType() {
        return BlackFridayRule.class;
    }
}
