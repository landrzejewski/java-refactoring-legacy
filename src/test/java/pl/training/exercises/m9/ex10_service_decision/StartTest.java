package pl.training.exercises.m9.ex10_service_decision;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m9.ex10_service_decision.start.ServiceExtractionAdvisor;

/** Po poprawieniu doradcy przestaw tu hooki na {@code true} (README, kroki 2 i 3). */
@DisplayName("m9/ex10 start")
final class StartTest extends ServiceDecisionContractTest {
    @Override
    protected ExtractionAdvice newAdvisor() {
        return new ServiceExtractionAdvisor();
    }
}
