package pl.training.exercises.m9.ex08_shipment_events;

/** Kontrakt ćwiczenia: operacje wysyłki i odczyty, przez które testy rozmawiają z wariantami. Nie zmieniaj go. */
public interface Shipments {
    void createShipment(String shipmentId, String orderId, String customerId);

    /** Magazyn nadał paczkę u przewoźnika i dostał numer przesyłki. */
    void dispatch(String shipmentId, String trackingNumber);

    /** Jeden przebieg przekaźnika skrzynki nadawczej. W wariancie bez skrzynki nic nie robi. */
    void deliverPendingEvents();

    /** {@code CREATED} albo {@code DISPATCHED}. */
    String shipmentStatus(String shipmentId);

    /**
     * Projekcja statusu zamówienia dla klienta: {@code "OCZEKUJE"} albo {@code "W DRODZE: <numery przesyłek>"}.
     * Utrzymuje ją moduł zamówień w tabeli odczytowej {@code order_tracking}.
     */
    String orderTracking(String orderId);
}
