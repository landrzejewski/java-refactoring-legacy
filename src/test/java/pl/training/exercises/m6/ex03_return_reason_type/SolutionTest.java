package pl.training.exercises.m6.ex03_return_reason_type;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex03 solution")
final class SolutionTest extends ReturnRecordsContractTest {
    @Override
    protected ReturnRecords newDesk() {
        return new pl.training.exercises.m6.ex03_return_reason_type.solution.ReturnDesk();
    }

    /** Rozwiązanie zapisuje nieznany kod jako NLN: to zmiana zachowania, opisana w README. */
    @Override
    protected boolean keepsUnknownCodeAsIs() {
        return false;
    }
}
