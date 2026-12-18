package pl.training.workshop.m1.s06_software_aging;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s06 step1")
final class Step1Test extends ShippingPatchesContractTest {
    @Override
    protected ShippingCosts calculator() {
        return new pl.training.workshop.m1.s06_software_aging.step1.ShippingCostCalculator();
    }
}
