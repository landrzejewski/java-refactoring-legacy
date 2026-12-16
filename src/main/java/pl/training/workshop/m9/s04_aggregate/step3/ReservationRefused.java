package pl.training.workshop.m9.s04_aggregate.step3;

/** Agregat odmówił operacji, bo złamałaby jego niezmiennik. */
public final class ReservationRefused extends RuntimeException {
    public ReservationRefused(String reason) {
        super(reason);
    }
}
