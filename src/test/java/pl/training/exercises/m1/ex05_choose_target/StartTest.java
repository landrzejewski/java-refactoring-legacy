package pl.training.exercises.m1.ex05_choose_target;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex05 start")
final class StartTest extends TargetAnalysisContractTest {
    @Override
    protected TargetAnalysis analysis() {
        return new pl.training.exercises.m1.ex05_choose_target.start.Analysis();
    }
}
