package pl.training.workshop.m3.s12_cleanarchitecture.step3;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.adapter.ReservationController;

/**
 * Punkt startowy aplikacji. Na razie tylko tworzy kontroler, a graf obiektów składa sam kontroler.
 * W kroku 4 ta klasa stanie się prawdziwym composition root.
 * <p>Test woła tylko tę metodę, więc refaktoryzacja konstruktorów na żywo go nie psuje.
 */
public final class CinemaApplication {
    private CinemaApplication() {
    }

    public static ReservationController reservationController(RowStore db, Outbox outbox) {
        return new ReservationController(db, outbox);
    }
}
