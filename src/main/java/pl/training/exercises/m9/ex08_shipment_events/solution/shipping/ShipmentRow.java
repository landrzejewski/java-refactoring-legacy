package pl.training.exercises.m9.ex08_shipment_events.solution.shipping;

/** Wiersz tabeli {@code shipments}. Wewnętrzny: inne moduły dostają dane w zdarzeniu. */
record ShipmentRow(String shipmentId, String orderId, String customerId, String status, String trackingNumber) {
}
