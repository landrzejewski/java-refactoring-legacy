package pl.training.exercises.m6.ex10_carrier_adapter.solution;

/** Wynik zamówienia kuriera: numer przesyłki albo powód odrzucenia. Awaria techniczna to wyjątek, nie wynik. */
record Booking(String trackingNumber, String rejection) {
    static Booking booked(String trackingNumber) {
        return new Booking(trackingNumber, null);
    }

    static Booking rejected(String reason) {
        return new Booking(null, reason);
    }

    boolean isRejected() {
        return rejection != null;
    }
}
