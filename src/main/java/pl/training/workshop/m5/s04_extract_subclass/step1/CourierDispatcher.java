package pl.training.workshop.m5.s04_extract_subclass.step1;

import pl.training.workshop.m5.s04_extract_subclass.Courier;

/** Zleca przesyłkę kurierowi. Pyta przesyłkę o znacznik, żeby wiedzieć, czy umówić termin. */
public class CourierDispatcher {
    private final Courier courier;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierDispatcher(Courier courier) {
        this.courier = courier;
    }

    public void dispatch(Shipment shipment) {
        if (shipment.isCarryIn()) {
            courier.bookAppointment(shipment.address());
        }
        courier.pickUp(shipment.label(), shipment.requiresTwoCouriers() ? 2 : 1);
    }
}
