package pl.training.exercises.m4.ex06_shipment_address;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex06_shipment_address.start.DispatchDesk;
import pl.training.exercises.m4.ex06_shipment_address.start.Shipment;

@DisplayName("m4/ex06 start")
final class StartTest extends ShipmentAddressContractTest {
    @Override
    protected ShipmentView newShipment(String id, String name, String street, String city, String postalCode,
            String country) {
        return new Shipment(id, name, street, city, postalCode, country);
    }

    @Override
    protected Dispatching newDispatchDesk() {
        return new DispatchDesk();
    }
}
