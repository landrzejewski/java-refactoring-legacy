package pl.training.workshop.m9.s04_aggregate.step3;

import java.util.HashMap;
import java.util.Map;

/** Repozytorium rezerwacji bez kontroli wersji: rezerwacji nie zmieniają równocześnie dwie osoby. */
public final class ReservationRepository {
    private final Map<String, Reservation> rows = new HashMap<>();

    public Reservation find(String id) {
        return rows.get(id);
    }

    public void save(Reservation reservation) {
        rows.put(reservation.id(), reservation);
    }

    public void delete(String id) {
        rows.remove(id);
    }
}
