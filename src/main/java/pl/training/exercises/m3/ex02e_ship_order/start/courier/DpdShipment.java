package pl.training.exercises.m3.ex02e_ship_order.start.courier;

/** Odpowiedź API kuriera. Typ techniczny. */
public record DpdShipment(String status, String waybill, String error) {
}
