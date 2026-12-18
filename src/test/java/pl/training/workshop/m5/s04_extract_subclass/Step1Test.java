package pl.training.workshop.m5.s04_extract_subclass;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s04_extract_subclass.step1.CourierDispatcher;
import pl.training.workshop.m5.s04_extract_subclass.step1.Shipment;
import pl.training.workshop.m5.s04_extract_subclass.step1.ShippingDesk;

@DisplayName("m5/s04 step1")
final class Step1Test extends ShipmentContractTest {
    @Override
    protected ShippingDeskOperations newDesk() {
        return new ShippingDesk();
    }

    @Override
    protected void dispatch(ShipmentInfo shipment, Courier courier) {
        new CourierDispatcher(courier).dispatch((Shipment) shipment);
    }
}
