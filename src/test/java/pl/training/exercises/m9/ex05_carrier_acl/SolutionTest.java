package pl.training.exercises.m9.ex05_carrier_acl;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex05 solution")
final class SolutionTest extends CarrierAclContractTest {
    @Override
    protected ShippingOperations newShipping() {
        return new pl.training.exercises.m9.ex05_carrier_acl.solution.ShippingDesk();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex05_carrier_acl.solution";
    }
}
