package pl.training.exercises.m4.ex06_shipment_address;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m4.ex06_shipment_address.solution.Address;

import pl.training.exercises.m4.ex06_shipment_address.solution.DispatchDesk;
import pl.training.exercises.m4.ex06_shipment_address.solution.Shipment;

@DisplayName("m4/ex06 solution")
final class SolutionTest extends ShipmentAddressContractTest {
    @Override
    protected ShipmentView newShipment(String id, String name, String street, String city, String postalCode,
            String country) {
        return new Shipment(id, name, street, city, postalCode, country);
    }

    @Override
    protected Dispatching newDispatchDesk() {
        return new DispatchDesk();
    }

    @Test
    @DisplayName("adres jest obiektem wartości: równy, gdy dane są równe")
    void addressIsValueObject() {
        Shipment first = new Shipment("PRZ-1", "Anna", "ul. Lipowa 5", "Poznań", "60-001", "PL");
        Shipment second = new Shipment("PRZ-2", "Ewa", "ul. Lipowa 5", "Poznań", "60-001", "PL");
        assertEquals(first.address(), second.address());
        assertEquals(new Address("ul. Lipowa 5", "Poznań", "60-001", "PL"), first.address());
    }
}
