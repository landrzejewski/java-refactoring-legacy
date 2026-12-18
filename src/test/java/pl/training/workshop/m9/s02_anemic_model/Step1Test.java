package pl.training.workshop.m9.s02_anemic_model;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s02 step1")
final class Step1Test extends OrderModelContractTest {
    @Override
    protected OrderDesk newDesk() {
        return new pl.training.workshop.m9.s02_anemic_model.step1.OrderDeskApp();
    }
}
