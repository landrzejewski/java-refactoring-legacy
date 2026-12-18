package pl.training.workshop.m2.s06_coverage_mutation;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s06 step2")
final class Step2Test extends RefundPolicyContractTest {
    @Override
    protected RefundRules newPolicy() {
        return new pl.training.workshop.m2.s06_coverage_mutation.step2.RefundPolicy();
    }
}
