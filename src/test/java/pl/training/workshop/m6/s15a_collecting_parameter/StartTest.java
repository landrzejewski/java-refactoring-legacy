package pl.training.workshop.m6.s15a_collecting_parameter;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s15a start")
final class StartTest extends OrderValidationContractTest {
    @Override
    protected OrderValidation newValidator() {
        return new pl.training.workshop.m6.s15a_collecting_parameter.start.OrderValidator();
    }
}
