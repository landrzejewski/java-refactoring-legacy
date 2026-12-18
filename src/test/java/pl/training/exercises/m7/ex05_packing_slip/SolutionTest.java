package pl.training.exercises.m7.ex05_packing_slip;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex05 solution")
final class SolutionTest extends PackingSlipContractTest {
    @Override
    protected SlipPrinter printer() {
        return new pl.training.exercises.m7.ex05_packing_slip.solution.PackingSlipPrinter();
    }
}
