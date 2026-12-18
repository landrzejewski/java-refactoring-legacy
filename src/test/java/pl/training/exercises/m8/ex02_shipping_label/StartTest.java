package pl.training.exercises.m8.ex02_shipping_label;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex02 start")
final class StartTest extends ShippingLabelContractTest {
    @Override
    protected Labels labels() {
        return new pl.training.exercises.m8.ex02_shipping_label.start.ShippingLabel();
    }

    @Override
    protected boolean printsCountry() {
        return false;
    }
}
