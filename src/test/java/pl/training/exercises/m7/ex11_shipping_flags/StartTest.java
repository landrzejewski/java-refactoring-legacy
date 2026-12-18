package pl.training.exercises.m7.ex11_shipping_flags;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m7.ex11_shipping_flags.start.CheckoutShipping;
import pl.training.exercises.m7.ex11_shipping_flags.start.ReturnPickup;
import pl.training.exercises.m7.ex11_shipping_flags.start.ShippingService;

@DisplayName("m7/ex11 start")
final class StartTest extends ShippingContractTest {
    @Override
    protected Shipment shipFromForm(Order order, boolean expressChecked, boolean insuranceChecked) {
        return new CheckoutShipping(new ShippingService()).shipFromForm(order, expressChecked, insuranceChecked);
    }

    @Override
    protected Shipment pickupReturn(Order order) {
        return new ReturnPickup(new ShippingService()).schedule(order);
    }
}
