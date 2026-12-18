package pl.training.workshop.m9.s04_aggregate.start;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Worek na dane (model anemiczny): oddaje swoje żywe kolekcje, więc reguł o miejscach musi pilnować każdy, kto
 * go używa. Nic nie broni przed dopisaniem miejsca do {@code getTaken()} bez rezerwacji ani przed rezerwacją
 * 7 miejsc.
 */
public final class Screening {
    private final int rows = 3;
    private final int seatsPerRow = 4;
    private final Set<String> taken = new TreeSet<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    /** Żywy zbiór: każdy może go zmienić z pominięciem reguł. */
    public Set<String> getTaken() {
        return taken;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }
}
