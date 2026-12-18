package pl.training.workshop.m9.s01_boundaries;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s01 step2")
final class Step2Test extends LoyaltyBoundaryContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s01_boundaries.step2.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s01_boundaries.step2";
    }

    @Override
    protected Set<String> knownBoundaryViolations() {
        return Set.of("orders uses loyalty.PointsLedger", "orders uses loyalty.PointsPolicy");
    }
}
