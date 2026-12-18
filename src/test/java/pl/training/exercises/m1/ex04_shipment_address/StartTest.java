package pl.training.exercises.m1.ex04_shipment_address;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex04 start")
final class StartTest extends ShipmentContractTest {
    @Override
    protected ShipmentCreation desk() {
        return new pl.training.exercises.m1.ex04_shipment_address.start.ShipmentDesk();
    }
}
