package pl.training.exercises.m6.ex02_carrier_polymorphism;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex02 start")
final class StartTest extends CarrierContractTest {
    @Override
    protected CarrierCatalog newCatalog() {
        return new pl.training.exercises.m6.ex02_carrier_polymorphism.start.CarrierModule();
    }
}
