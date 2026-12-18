package pl.training.workshop.m5.s04_extract_subclass.step4;

import pl.training.workshop.m5.s04_extract_subclass.Courier;

/** Zleca przesyłkę kurierowi. Pyta przesyłkę o potrzebę (umówienie terminu), a nie o jej wariant. */
public class CourierDispatcher {
    private final Courier courier;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierDispatcher(Courier courier) {
        this.courier = courier;
    }

    public void dispatch(Shipment shipment) {
        if (shipment.needsDeliveryAppointment()) {
            courier.bookAppointment(shipment.address());
        }
        courier.pickUp(shipment.label(), shipment.requiresTwoCouriers() ? 2 : 1);
    }
}
