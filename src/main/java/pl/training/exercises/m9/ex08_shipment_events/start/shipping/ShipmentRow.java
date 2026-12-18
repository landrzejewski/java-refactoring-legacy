package pl.training.exercises.m9.ex08_shipment_events.start.shipping;

/** Wiersz tabeli {@code shipments}. */
public record ShipmentRow(String shipmentId, String orderId, String customerId, String status, String trackingNumber) {
}
