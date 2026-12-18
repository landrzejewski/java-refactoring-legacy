package pl.training.exercises.m3.ex05_carrier_strategy;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex05 start")
final class StartTest extends CarrierDeskContractTest {
    @Override
    protected CarrierDesk shipping() {
        return new pl.training.exercises.m3.ex05_carrier_strategy.start.Shipping();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex05_carrier_strategy.start";
    }
}
