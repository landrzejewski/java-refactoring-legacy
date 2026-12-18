package pl.training.exercises.m1.ex07_label_printer;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex07 solution")
final class SolutionTest extends LabelPrinterContractTest {
    @Override
    protected LabelPrinting printer() {
        return new pl.training.exercises.m1.ex07_label_printer.solution.LabelPrinter();
    }

    @Override
    protected StrategyDecision decision() {
        return pl.training.exercises.m1.ex07_label_printer.solution.LabelDecision.decide();
    }
}
