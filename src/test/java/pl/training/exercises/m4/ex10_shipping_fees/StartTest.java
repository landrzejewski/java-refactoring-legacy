package pl.training.exercises.m4.ex10_shipping_fees;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex10 start")
final class StartTest extends ShippingFeesContractTest {
    @Override
    protected FeeCalculator newFees(CourierApi courier) {
        return new pl.training.exercises.m4.ex10_shipping_fees.start.ShippingFees(courier);
    }
}
