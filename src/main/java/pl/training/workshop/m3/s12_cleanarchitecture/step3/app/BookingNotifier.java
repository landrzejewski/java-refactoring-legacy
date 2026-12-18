package pl.training.workshop.m3.s12_cleanarchitecture.step3.app;

/**
 * Port wyjściowy: "daj znać, że rezerwacja powstała". Nazwany potrzebą przypadku użycia, a nie
 * mechanizmem (temat, format komunikatu, broker).
 * <p>Powstał w kroku 2. Do końca sceny zmienia się tylko jego pakiet.
 */
public interface BookingNotifier {
    void reservationCreated(String id, NewReservation reservation);
}
