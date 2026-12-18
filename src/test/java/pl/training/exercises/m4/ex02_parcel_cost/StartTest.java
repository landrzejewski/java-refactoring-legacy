package pl.training.exercises.m4.ex02_parcel_cost;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex02 start")
final class StartTest extends ParcelPricingContractTest {
    @Override
    protected ParcelPricing newCalculator(Clock clock) {
        return new pl.training.exercises.m4.ex02_parcel_cost.start.ParcelCostCalculator(clock);
    }
}
