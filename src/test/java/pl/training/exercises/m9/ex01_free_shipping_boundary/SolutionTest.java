package pl.training.exercises.m9.ex01_free_shipping_boundary;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex01 solution")
final class SolutionTest extends FreeShippingContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.exercises.m9.ex01_free_shipping_boundary.solution.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex01_free_shipping_boundary.solution";
    }

    @Override
    protected Set<String> knownBoundaryViolations() {
        return Set.of();
    }
}
