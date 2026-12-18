package pl.training.exercises.m6.ex07_returns_state;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex07 solution")
final class SolutionTest extends ReturnRequestContractTest {
    @Override
    protected ReturnOperations newReturn(String id, BigDecimal amount, RefundGateway gateway) {
        return new pl.training.exercises.m6.ex07_returns_state.solution.ReturnRequest(id, amount, gateway);
    }
}
