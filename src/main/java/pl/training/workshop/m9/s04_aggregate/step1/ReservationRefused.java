package pl.training.workshop.m9.s04_aggregate.step1;

/**
 * Agregat odmówił operacji, bo złamałaby jego niezmiennik. Wyjątek zastępuje komunikaty błędów rozrzucone
 * po kanałach. Tłumaczenie na tekst dla klienta robi {@code CinemaApp}.
 */
public final class ReservationRefused extends RuntimeException {
    public ReservationRefused(String reason) {
        super(reason);
    }
}
