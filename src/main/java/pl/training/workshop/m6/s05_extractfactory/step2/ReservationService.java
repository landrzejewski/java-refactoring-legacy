package pl.training.workshop.m6.s05_extractfactory.step2;

import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s05_extractfactory.Reservation;

/**
 * Krok 2: serwis deleguje budowę rezerwacji do {@link ReservationFactory}.
 *
 * <p>Co się zmieniło: pola {@code clock} i {@code sequence} oraz metoda {@code newReservation} zniknęły,
 * doszło pole {@code factory}. Serwis zajmuje się tylko dostępnością miejsc.
 * Co bez zmian: konstruktor {@code ReservationService(Clock)}, więc klienci serwisu niczego nie zauważają.
 * Zostaje na krok 3: serwis sam tworzy fabrykę, więc nie da się mu podać innej.
 */
public final class ReservationService {
    private final ReservationFactory factory;
    private final Set<String> takenSeats = new HashSet<>();

    public ReservationService(Clock clock) {
        this.factory = new ReservationFactory(clock); // serwis wciąż sam decyduje, jaką fabrykę ma
    }

    public Reservation reserve(String channel, String email, List<String> seats) {
        requireFree(seats);
        Reservation reservation = factory.create(channel, email, seats);
        takenSeats.addAll(seats);
        return reservation;
    }

    public Reservation reserveGroup(String email, List<String> seats) {
        if (seats.size() < 10) {
            throw new IllegalArgumentException("group needs 10+ seats");
        }
        requireFree(seats);
        Reservation reservation = factory.create("ONLINE", email, seats);
        takenSeats.addAll(seats);
        return reservation;
    }

    private void requireFree(List<String> seats) {
        for (String seat : seats) {
            if (takenSeats.contains(seat)) {
                throw new IllegalStateException("seat taken: " + seat);
            }
        }
    }
}
