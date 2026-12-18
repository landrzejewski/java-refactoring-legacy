package pl.training.exercises.m3.ex02e_ship_order.solution.shipping;

/** Wynik zamówienia kuriera w języku reguł wysyłki. */
public record Booking(boolean accepted, String waybill, String rejectionReason) {
}
