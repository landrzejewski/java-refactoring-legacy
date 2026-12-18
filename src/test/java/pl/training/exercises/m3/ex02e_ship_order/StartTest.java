package pl.training.exercises.m3.ex02e_ship_order;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex02e start")
final class StartTest extends ShippingContractTest {
    @Override
    protected Shipping app(CourierHttp http) {
        return pl.training.exercises.m3.ex02e_ship_order.start.ShippingApp.create(http);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex02e_ship_order.start";
    }

    @Override
    protected boolean shippingDependsOnCourier() {
        return true;
    }
}
