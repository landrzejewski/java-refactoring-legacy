package pl.training.exercises.m6.ex13_return_lines;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex13 solution")
final class SolutionTest extends ReturnDeskContractTest {
    @Override
    protected ReturnDesk newDesk(Warehouse warehouse, RefundGateway gateway) {
        return new pl.training.exercises.m6.ex13_return_lines.solution.ReturnCounter(warehouse, gateway);
    }
}
