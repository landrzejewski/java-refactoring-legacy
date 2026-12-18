package pl.training.workshop.m9.s02_anemic_model;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s02 step5")
final class Step5Test extends OrderModelContractTest {
    @Override
    protected OrderDesk newDesk() {
        return new pl.training.workshop.m9.s02_anemic_model.step5.OrderDeskApp();
    }

    @Override
    protected boolean allEntriesEnforceRules() {
        return true;
    }

    @Override
    protected boolean linesAreReadOnly() {
        return true;
    }
}
