package pl.training.workshop.m3.s12_cleanarchitecture.step3.app;

/**
 * Port wyjściowy zdefiniowany przez potrzebę przypadku użycia: "zapisz rezerwację". Zwraca
 * identyfikator. Gdy nie da się zapisać, rzuca {@link IllegalStateException}, bez szczegółów bazy w
 * kontrakcie.
 * <p>Powstał w kroku 2. Do końca sceny zmienia się tylko jego pakiet.
 */
public interface ReservationStore {
    String save(NewReservation reservation);
}
