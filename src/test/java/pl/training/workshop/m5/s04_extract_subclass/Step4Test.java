package pl.training.workshop.m5.s04_extract_subclass;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s04_extract_subclass.step4.CourierDispatcher;
import pl.training.workshop.m5.s04_extract_subclass.step4.Shipment;
import pl.training.workshop.m5.s04_extract_subclass.step4.ShippingDesk;

@DisplayName("m5/s04 step4")
final class Step4Test extends ShipmentContractTest {
    @Override
    protected ShippingDeskOperations newDesk() {
        return new ShippingDesk();
    }

    @Override
    protected void dispatch(ShipmentInfo shipment, Courier courier) {
        new CourierDispatcher(courier).dispatch((Shipment) shipment);
    }
}
