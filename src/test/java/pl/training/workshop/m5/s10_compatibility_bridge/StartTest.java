package pl.training.workshop.m5.s10_compatibility_bridge;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s10_compatibility_bridge.start.BlackFridayRule;
import pl.training.workshop.m5.s10_compatibility_bridge.start.DiscountRuleRegistry;
import pl.training.workshop.m5.s10_compatibility_bridge.start.LoyaltyRule;
import pl.training.workshop.m5.s10_compatibility_bridge.start.PromoModule;
import pl.training.workshop.m5.s10_compatibility_bridge.start.WholesaleRule;

@DisplayName("m5/s10 start")
final class StartTest extends DiscountRuleContractTest {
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
