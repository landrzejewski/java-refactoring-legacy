package pl.training.exercises.m1.ex02_picking_fee;

import org.junit.jupiter.api.DisplayName;

/** Gdy wyodrębnisz regułę, nadpisz tu {@code fee()} - np. {@code return start.PickingFeeRule::fee;}. */
@DisplayName("m1/ex02 start")
final class StartTest extends PickingFeeContractTest {
    @Override
    protected Dispatching job() {
        return new pl.training.exercises.m1.ex02_picking_fee.start.DispatchJob();
    }
}
