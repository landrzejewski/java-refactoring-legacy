package pl.training.exercises.m5.ex10_shipping_rule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m5.ex10_shipping_rule.solution.FuelRule;
import pl.training.exercises.m5.ex10_shipping_rule.solution.OversizeParcelRule;
import pl.training.exercises.m5.ex10_shipping_rule.solution.PalletLiftRule;
import pl.training.exercises.m5.ex10_shipping_rule.solution.RuleCatalog;
import pl.training.exercises.m5.ex10_shipping_rule.solution.ShippingRule;

@DisplayName("m5/ex10 solution")
final class SolutionTest extends ShippingRuleContractTest {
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

    /** Oba przeciążenia register mają spokrewnione typy parametrów, więc muszą działać tak samo. */
    @Test
    @DisplayName("register(Object) i register(ShippingRule) dają ten sam katalog")
    void bothOverloadsBehaveTheSame() {
        RuleCatalog typed = new RuleCatalog();
        RuleCatalog legacy = new RuleCatalog();
        for (ShippingRule<?> rule : List.<ShippingRule<?>>of(new OversizeParcelRule(), new PalletLiftRule(), new FuelRule())) {
            typed.register(rule);
            legacy.register((Object) rule);
        }
        Shipment parcel = new ParcelShipment("P-1", new BigDecimal("31"));
        assertEquals(typed.supportedTypes(), legacy.supportedTypes());
        assertEquals(typed.surchargeFor(parcel), legacy.surchargeFor(parcel));
    }
}
