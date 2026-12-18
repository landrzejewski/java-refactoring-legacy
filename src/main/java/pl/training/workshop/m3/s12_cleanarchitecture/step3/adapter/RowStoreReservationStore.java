package pl.training.workshop.m3.s12_cleanarchitecture.step3.adapter;

import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.app.NewReservation;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.app.ReservationStore;

/**
 * Adapter wyjściowy portu {@link ReservationStore}: mapuje rekord {@link NewReservation} na kolumny
 * tabeli {@code RowStore}. Tylko on zna kolejność kolumn.
 * <p>Powstał w kroku 2. Do końca sceny zmienia się tylko jego pakiet i importy.
 */
public final class RowStoreReservationStore implements ReservationStore {
    private final RowStore db;

    public RowStoreReservationStore(RowStore db) {
        this.db = db;
    }

    @Override
    public String save(NewReservation reservation) {
        return db.insert(new Object[] {
                reservation.email(), reservation.format(), reservation.seats(), reservation.total()});
    }
}
