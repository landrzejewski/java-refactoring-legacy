package pl.training.workshop.m9.s02_anemic_model;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s02 step4")
final class Step4Test extends OrderModelContractTest {
    @Override
    protected OrderDesk newDesk() {
        return new pl.training.workshop.m9.s02_anemic_model.step4.OrderDeskApp();
    }

    @Override
    protected boolean allEntriesEnforceRules() {
        return true;
    }
}
