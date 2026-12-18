package pl.training.exercises.m6.ex10_carrier_adapter.solution;

import pl.training.exercises.m6.ex10_carrier_adapter.Carrier;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdClient;
import pl.training.exercises.m6.ex10_carrier_adapter.InPostClient;
import pl.training.exercises.m6.ex10_carrier_adapter.ShipmentBooking;

/** Rozwiązanie: obsługa wysyłki zna tylko {@link CarrierGateway}. */
public class ShippingService implements ShipmentBooking {
    private final CarrierGateway gateway;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingService(Carrier carrier, InPostClient inPost, DpdClient dpd) {
        this.gateway = CarrierGateways.forCarrier(carrier, inPost, dpd);
    }

    @Override
    public String ship(String orderId, int weightGrams, String postCode) {
        Booking booking = gateway.book(orderId, weightGrams, postCode);
        return booking.isRejected() ? "REJECTED: " + booking.rejection() : booking.trackingNumber();
    }
}
