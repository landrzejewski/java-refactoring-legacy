package pl.training.exercises.m9.ex05_carrier_acl.solution;

/** Stan przesyłki w języku naszego modułu wysyłki - niezależny od kodów przewoźnika. */
enum ShipmentStatus {
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    IN_PARCEL_LOCKER,
    DELIVERY_FAILED,
    RETURNING;

    /** Doręczenie w rozumieniu sklepu: od niego liczy się termin zwrotu. */
    boolean isDelivered() {
        return this == DELIVERED || this == IN_PARCEL_LOCKER;
    }
}
