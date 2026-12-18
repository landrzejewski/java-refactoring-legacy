package pl.training.exercises.m9.ex10_service_decision;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m9.ex10_service_decision.solution.ServiceExtractionAdvisor;

@DisplayName("m9/ex10 solution")
final class SolutionTest extends ServiceDecisionContractTest {
    @Override
    protected ExtractionAdvice newAdvisor() {
        return new ServiceExtractionAdvisor();
    }

    @Override
    protected boolean decisionRulesFixed() {
        return true;
    }

    @Override
    protected boolean checksDataAndCommunication() {
        return true;
    }
}
