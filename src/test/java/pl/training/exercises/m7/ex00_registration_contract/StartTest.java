package pl.training.exercises.m7.ex00_registration_contract;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex00 start")
final class StartTest extends RegistrationContractTest {
    @Override
    protected RegistrationValidation newValidator() {
        return new pl.training.exercises.m7.ex00_registration_contract.start.CustomerRegistrationValidator();
    }
}
