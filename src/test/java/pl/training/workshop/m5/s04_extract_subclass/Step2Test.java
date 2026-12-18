package pl.training.workshop.m5.s04_extract_subclass;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s04_extract_subclass.step2.CourierDispatcher;
import pl.training.workshop.m5.s04_extract_subclass.step2.Shipment;
import pl.training.workshop.m5.s04_extract_subclass.step2.ShippingDesk;

@DisplayName("m5/s04 step2")
final class Step2Test extends ShipmentContractTest {
    @Override
    protected ShippingDeskOperations newDesk() {
        return new ShippingDesk();
    }

    @Override
    protected void dispatch(ShipmentInfo shipment, Courier courier) {
        new CourierDispatcher(courier).dispatch((Shipment) shipment);
    }
}
