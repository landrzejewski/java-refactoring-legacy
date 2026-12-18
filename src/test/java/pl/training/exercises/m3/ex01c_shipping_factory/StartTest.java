package pl.training.exercises.m3.ex01c_shipping_factory;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01c start")
final class StartTest extends ShipmentsContractTest {
    @Override
    protected Shipments shipments(CourierApi courier) {
        return new pl.training.exercises.m3.ex01c_shipping_factory.start.ShippingService(courier);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01c_shipping_factory.start";
    }

    @Override
    protected int typesInVariant() {
        return 6;
    }
}
