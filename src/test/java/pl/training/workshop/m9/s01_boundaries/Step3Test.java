package pl.training.workshop.m9.s01_boundaries;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s01 step3")
final class Step3Test extends LoyaltyBoundaryContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s01_boundaries.step3.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s01_boundaries.step3";
    }

    @Override
    protected Set<String> knownBoundaryViolations() {
        return Set.of();
    }
}
