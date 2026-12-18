package pl.training.exercises.m3.ex01b_address_validation;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01b start")
final class StartTest extends AddressChecksContractTest {
    @Override
    protected AddressChecks checks() {
        return new pl.training.exercises.m3.ex01b_address_validation.start.Addresses();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01b_address_validation.start";
    }

    @Override
    protected boolean hasFlagParameters() {
        return true;
    }
}
