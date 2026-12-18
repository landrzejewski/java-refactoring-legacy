package pl.training.workshop.m5.s10_compatibility_bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m5.s10_compatibility_bridge.step3.BlackFridayRule;
import pl.training.workshop.m5.s10_compatibility_bridge.step3.DiscountRule;
import pl.training.workshop.m5.s10_compatibility_bridge.step3.DiscountRuleRegistry;
import pl.training.workshop.m5.s10_compatibility_bridge.step3.LoyaltyRule;
import pl.training.workshop.m5.s10_compatibility_bridge.step3.PromoModule;
import pl.training.workshop.m5.s10_compatibility_bridge.step3.WholesaleRule;

@DisplayName("m5/s10 step3")
final class Step3Test extends DiscountRuleContractTest {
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

    /** Krok 3: dwa przeciążenia o spokrewnionych typach parametrów muszą działać tak samo (slajd 5.5). */
    @Test
    @DisplayName("register(Object) i register(DiscountRule) dają te same rejestracje i rabaty")
    void bothOverloadsBehaveTheSame() {
        DiscountRuleRegistry typed = new DiscountRuleRegistry();
        DiscountRuleRegistry legacy = new DiscountRuleRegistry();
        for (DiscountRule<?> rule : List.<DiscountRule<?>>of(new WholesaleRule(), new LoyaltyRule(), new BlackFridayRule())) {
            typed.register(rule);
            legacy.register((Object) rule);
        }
        Order order = new WholesaleOrder("ZAM-2", new BigDecimal("2000.00"), "5260001246");
        assertEquals(typed.registrations(), legacy.registrations());
        assertEquals(typed.discountFor(order), legacy.discountFor(order));
    }

    @Test
    @DisplayName("pliki klas reguł: WholesaleRule ma most apply(Order), BlackFridayRule nie")
    void bridgeMethodsInRuleClasses() {
        assertEquals(List.of("apply(Order) bridge", "apply(WholesaleOrder)"), applyMethods(WholesaleRule.class));
        assertEquals(List.of("apply(Order)"), applyMethods(BlackFridayRule.class));
    }
}
