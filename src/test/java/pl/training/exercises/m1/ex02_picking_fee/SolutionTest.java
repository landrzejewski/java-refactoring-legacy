package pl.training.exercises.m1.ex02_picking_fee;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex02 solution")
final class SolutionTest extends PickingFeeContractTest {
    @Override
    protected Dispatching job() {
        return new pl.training.exercises.m1.ex02_picking_fee.solution.DispatchJob();
    }

    @Override
    protected PickingFee fee() {
        return pl.training.exercises.m1.ex02_picking_fee.solution.PickingFeeRule::fee;
    }
}
