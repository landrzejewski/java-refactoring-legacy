package pl.training.exercises.m1.ex01_returns_findings;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex01 start")
final class StartTest extends ReturnsDeskContractTest {
    @Override
    protected RefundCalculation desk() {
        return new pl.training.exercises.m1.ex01_returns_findings.start.ReturnsDesk();
    }

    @Override
    protected Map<Observation, Finding> findings() {
        return pl.training.exercises.m1.ex01_returns_findings.start.ReturnsDeskFindings.all();
    }
}
