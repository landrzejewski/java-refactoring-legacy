package pl.training.exercises.m3.ex01c_shipping_factory;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01c solution")
final class SolutionTest extends ShipmentsContractTest {
    @Override
    protected Shipments shipments(CourierApi courier) {
        return new pl.training.exercises.m3.ex01c_shipping_factory.solution.ShippingService(courier);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01c_shipping_factory.solution";
    }

    @Override
    protected int typesInVariant() {
        return 2;
    }
}
