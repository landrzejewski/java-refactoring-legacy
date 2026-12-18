package pl.training.exercises.m4.ex06_shipment_address.solution;

import pl.training.exercises.m4.ex06_shipment_address.Dispatching;
import pl.training.exercises.m4.ex06_shipment_address.ShipmentView;

/** Rozwiązanie: biurko wysyłek pyta adres, zamiast samemu interpretować kraj i kod pocztowy. */
public class DispatchDesk implements Dispatching {

    public DispatchDesk() {
    }

    @Override
    public String carrierFor(ShipmentView shipment) {
        return addressOf(shipment).isDomestic() ? "INPOST" : "DHL";
    }

    @Override
    public String depotZoneFor(ShipmentView shipment) {
        return addressOf(shipment).postalZone();
    }

    /** Kontrakt podaje przesyłkę jako {@code ShipmentView}, więc adres składamy z jej getterów. */
    private static Address addressOf(ShipmentView shipment) {
        return new Address(shipment.recipientStreet(), shipment.recipientCity(), shipment.recipientPostalCode(),
                shipment.recipientCountry());
    }
}
