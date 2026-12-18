package pl.training.workshop.m9.s02_anemic_model;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s02 step3")
final class Step3Test extends OrderModelContractTest {
    @Override
    protected OrderDesk newDesk() {
        return new pl.training.workshop.m9.s02_anemic_model.step3.OrderDeskApp();
    }

    @Override
    protected boolean allEntriesEnforceRules() {
        return true;
    }
}
