package pl.training.workshop.m2.s02_two_hats;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s02 step1")
final class Step1Test extends TwoHatsContractTest {
    @Override
    protected Shipping newCalculator() {
        return new pl.training.workshop.m2.s02_two_hats.step1.ShippingCostCalculator();
    }
}
