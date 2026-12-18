package pl.training.workshop.m1.s04_smell_hunt;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s04 step1")
final class Step1Test extends OrderPlacementContractTest {
    @Override
    protected OrderPlacement service() {
        return new pl.training.workshop.m1.s04_smell_hunt.step1.OrderService();
    }
}
