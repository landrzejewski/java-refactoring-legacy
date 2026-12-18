package pl.training.exercises.m9.ex08_shipment_events.solution.shipping;

import java.time.Instant;

import pl.training.exercises.m9.ex08_shipment_events.solution.events.DomainEvent;

/** Zdarzenie modułu wysyłki: paczka nadana. Niesie wszystko, czego potrzebują odbiorcy. */
public record ShipmentDispatched(String shipmentId, String orderId, String customerId, String trackingNumber,
                                 Instant dispatchedAt) implements DomainEvent {
    @Override
    public String eventId() {
        return "ShipmentDispatched/" + shipmentId;
    }
}
