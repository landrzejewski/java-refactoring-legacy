package pl.training.workshop.m6.s08_state;

import java.util.List;

/**
 * Stabilny kontrakt rezerwacji - wspólny dla start i wszystkich kroków.
 *
 * <p>Test tabeli przejść ({@code S08EquivalenceTest}) zna tylko ten interfejs, więc wnętrze
 * {@code Reservation} można dowolnie przebudować. Obserwowalne są: status po operacji,
 * lista efektów w kolejności i komunikat wyjątku przy niedozwolonym przejściu.
 */
public interface ReservationActions {
    void pay();

    void use();

    void expire();

    void cancel();

    Status status();

    /** Efekty uboczne w kolejności wystąpienia. */
    List<String> effects();
}
