package pl.training.workshop.m5.s04_extract_subclass;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s04_extract_subclass.step3.CourierDispatcher;
import pl.training.workshop.m5.s04_extract_subclass.step3.Shipment;
import pl.training.workshop.m5.s04_extract_subclass.step3.ShippingDesk;

@DisplayName("m5/s04 step3")
final class Step3Test extends ShipmentContractTest {
    @Override
    protected ShippingDeskOperations newDesk() {
        return new ShippingDesk();
    }

    @Override
    protected void dispatch(ShipmentInfo shipment, Courier courier) {
        new CourierDispatcher(courier).dispatch((Shipment) shipment);
    }
}
