package pl.training.workshop.m2.s02_two_hats;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s02 start")
final class StartTest extends TwoHatsContractTest {
    @Override
    protected Shipping newCalculator() {
        return new pl.training.workshop.m2.s02_two_hats.start.ShippingCostCalculator();
    }
}
