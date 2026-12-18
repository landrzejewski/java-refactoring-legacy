package pl.training.workshop.m9.s01_boundaries;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s01 step1")
final class Step1Test extends LoyaltyBoundaryContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s01_boundaries.step1.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s01_boundaries.step1";
    }

    @Override
    protected Set<String> knownBoundaryViolations() {
        return Set.of("orders uses loyalty.PointsLedger");
    }
}
