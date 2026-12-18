package pl.training.exercises.m1.ex04_shipment_address;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m1.ex04_shipment_address.solution.Address;
import pl.training.exercises.m1.ex04_shipment_address.solution.ShipmentDesk;

@DisplayName("m1/ex04 solution")
final class SolutionTest extends ShipmentContractTest {
    @Override
    protected ShipmentCreation desk() {
        return new ShipmentDesk();
    }

    @Test
    @DisplayName("nowa sygnatura z Address daje tę samą etykietę co stara")
    void addressSignatureGivesSameLabel() {
        assertEquals(desk().createShipment("Rynek 1", "Kraków", "31-042", true, false, 6.0),
                new ShipmentDesk().createShipment(new Address("Rynek 1", "Kraków", "31-042"), true, false, 6.0));
    }
}
