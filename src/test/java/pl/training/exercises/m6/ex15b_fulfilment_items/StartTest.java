package pl.training.exercises.m6.ex15b_fulfilment_items;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex15b start")
final class StartTest extends FulfilmentContractTest {
    @Override
    protected Fulfilment newFulfilment() {
        return new pl.training.exercises.m6.ex15b_fulfilment_items.start.FulfilmentPlanner();
    }
}
