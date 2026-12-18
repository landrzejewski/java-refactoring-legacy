package pl.training.exercises.m3.ex01b_address_validation;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01b solution")
final class SolutionTest extends AddressChecksContractTest {
    @Override
    protected AddressChecks checks() {
        return new pl.training.exercises.m3.ex01b_address_validation.solution.Addresses();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01b_address_validation.solution";
    }

    @Override
    protected boolean hasFlagParameters() {
        return false;
    }
}
