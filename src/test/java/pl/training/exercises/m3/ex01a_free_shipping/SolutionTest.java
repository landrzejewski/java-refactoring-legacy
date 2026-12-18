package pl.training.exercises.m3.ex01a_free_shipping;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01a solution")
final class SolutionTest extends CheckoutMessagesContractTest {
    @Override
    protected CheckoutMessages checkout() {
        return new pl.training.exercises.m3.ex01a_free_shipping.solution.Checkout();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01a_free_shipping.solution";
    }

    @Override
    protected int filesWithThreshold() {
        return 1;
    }
}
