package pl.training.workshop.m6.s15a_collecting_parameter;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s15a step3")
final class Step3Test extends OrderValidationContractTest {
    @Override
    protected OrderValidation newValidator() {
        return new pl.training.workshop.m6.s15a_collecting_parameter.step3.OrderValidator();
    }
}
