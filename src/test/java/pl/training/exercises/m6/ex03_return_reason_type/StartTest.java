package pl.training.exercises.m6.ex03_return_reason_type;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex03 start")
final class StartTest extends ReturnRecordsContractTest {
    @Override
    protected ReturnRecords newDesk() {
        return new pl.training.exercises.m6.ex03_return_reason_type.start.ReturnDesk();
    }
}
