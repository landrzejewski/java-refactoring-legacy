package pl.training.exercises.m9.ex05_carrier_acl.start;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;

/** Przesyłki zamówień i ostatnie zdarzenie przewoźnika - przechowywane w modelu przewoźnika. */
class ShipmentService {
    private final Map<String, String> parcelByOrder = new HashMap<>();
    private final Map<String, CarrierEvent> lastEventByParcel = new HashMap<>();

    void register(String orderId, String parcelRef) {
        parcelByOrder.put(orderId, parcelRef);
    }

    void record(CarrierEvent event) {
        lastEventByParcel.put(event.parcelRef(), event);
    }

    /** Ostatnie zdarzenie albo {@code null}, gdy przewoźnik jeszcze nic nie przysłał. */
    CarrierEvent lastEvent(String orderId) {
        String parcel = parcelByOrder.get(orderId);
        if (parcel == null) {
            throw new IllegalArgumentException("unknown shipment " + orderId);
        }
        return lastEventByParcel.get(parcel);
    }

    boolean isDelivered(String orderId) {
        CarrierEvent event = lastEvent(orderId);
        return event != null && ("DLV".equals(event.code()) || "DLP".equals(event.code()));
    }
}
