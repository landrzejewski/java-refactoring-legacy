package pl.training.exercises.m6.ex10_carrier_adapter;

/** Kontrakt ćwiczenia: zamówienie kuriera dla zamówienia sklepu. Nie zmieniaj go. */
public interface ShipmentBooking {
    /** @return numer przesyłki albo {@code "REJECTED: <powód>"}. */
    String ship(String orderId, int weightGrams, String postCode);
}
