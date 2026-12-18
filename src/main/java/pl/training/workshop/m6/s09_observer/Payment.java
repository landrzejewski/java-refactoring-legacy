package pl.training.workshop.m6.s09_observer;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: opłata za rezerwację (kwota biletów, bez opłat).
 *
 * <p>To dane wejściowe serwisu, a nie zdarzenie. Zdarzenie {@code ReservationPaid} powstaje
 * w kroku 1 i niesie tylko to, czego potrzebują odbiorcy.
 */
public record Payment(String reservationId, String email, String phone, Money amount) {
}
