package pl.training.workshop.m5.s04_extract_subclass;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s04_extract_subclass.start.CourierDispatcher;
import pl.training.workshop.m5.s04_extract_subclass.start.Shipment;
import pl.training.workshop.m5.s04_extract_subclass.start.ShippingDesk;

@DisplayName("m5/s04 start")
final class StartTest extends ShipmentContractTest {
    @Override
    protected ShippingDeskOperations newDesk() {
        return new ShippingDesk();
    }

    @Override
    protected void dispatch(ShipmentInfo shipment, Courier courier) {
        new CourierDispatcher(courier).dispatch((Shipment) shipment);
    }
}
