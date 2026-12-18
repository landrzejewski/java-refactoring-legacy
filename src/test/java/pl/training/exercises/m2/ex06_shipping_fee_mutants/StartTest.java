package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex06 start")
final class StartTest extends ShippingFeeContractTest {
    @Override
    protected ShippingFees newPolicy() {
        return new pl.training.exercises.m2.ex06_shipping_fee_mutants.start.ShippingFeePolicy();
    }
}
