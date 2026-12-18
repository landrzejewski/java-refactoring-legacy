package pl.training.workshop.m2.s06_coverage_mutation;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s06 start")
final class StartTest extends RefundPolicyContractTest {
    @Override
    protected RefundRules newPolicy() {
        return new pl.training.workshop.m2.s06_coverage_mutation.start.RefundPolicy();
    }
}
