package pl.training.exercises.m9.ex05_carrier_acl.solution;

import java.util.HashMap;
import java.util.Map;

/** Przesyłki zamówień i ich ostatni stan - w naszym modelu. */
class ShipmentService {
    private final Map<String, String> parcelByOrder = new HashMap<>();
    private final Map<String, TrackingUpdate> lastUpdateByParcel = new HashMap<>();

    void register(String orderId, String parcelRef) {
        parcelByOrder.put(orderId, parcelRef);
    }

    void record(TrackingUpdate update) {
        lastUpdateByParcel.put(update.parcelRef(), update);
    }

    /** Ostatni stan albo {@code null}, gdy przewoźnik jeszcze nic nie przysłał. */
    TrackingUpdate lastUpdate(String orderId) {
        String parcel = parcelByOrder.get(orderId);
        if (parcel == null) {
            throw new IllegalArgumentException("unknown shipment " + orderId);
        }
        return lastUpdateByParcel.get(parcel);
    }

    boolean isDelivered(String orderId) {
        TrackingUpdate update = lastUpdate(orderId);
        return update != null && update.status().isDelivered();
    }
}
