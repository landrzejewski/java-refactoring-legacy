package pl.training.exercises.m4.ex06_shipment_address.start;

import pl.training.exercises.m4.ex06_shipment_address.Dispatching;
import pl.training.exercises.m4.ex06_shipment_address.ShipmentView;

/** Wybór przewoźnika i strefy sortowni. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class DispatchDesk implements Dispatching {

    public DispatchDesk() {
    }

    @Override
    public String carrierFor(ShipmentView shipment) {
        return "PL".equalsIgnoreCase(shipment.recipientCountry()) ? "INPOST" : "DHL";
    }

    @Override
    public String depotZoneFor(ShipmentView shipment) {
        if (!"PL".equalsIgnoreCase(shipment.recipientCountry())) {
            return "STREFA-ZAGR";
        }
        return "STREFA-" + shipment.recipientPostalCode().charAt(0);
    }
}
