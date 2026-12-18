package pl.training.exercises.m7.ex05_packing_slip;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex05 start")
final class StartTest extends PackingSlipContractTest {
    @Override
    protected SlipPrinter printer() {
        return new pl.training.exercises.m7.ex05_packing_slip.start.PackingSlipPrinter();
    }
}
