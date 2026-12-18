package pl.training.workshop.m8.s02_boy_scout;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s02 step2")
final class Step2Test extends PackingListContractTest {
    @Override
    protected PackingLists printer() {
        return new pl.training.workshop.m8.s02_boy_scout.step2.PackingListPrinter();
    }
}
