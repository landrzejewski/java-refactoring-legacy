package pl.training.workshop.m9.s02_anemic_model;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s02 step2")
final class Step2Test extends OrderModelContractTest {
    @Override
    protected OrderDesk newDesk() {
        return new pl.training.workshop.m9.s02_anemic_model.step2.OrderDeskApp();
    }
}
