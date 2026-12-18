package pl.training.workshop.m3.s11_dip.start;

import pl.training.workshop.m3.s11_dip.start.app.ConfirmReservation;

/**
 * Composition root wariantu: miejsce, które składa graf obiektów. W start nie ma jeszcze czego
 * składać, bo {@code ConfirmReservation} sam tworzy swoją zależność.
 * <p>Test woła tylko tę metodę, więc refaktoryzacja konstruktorów na żywo go nie psuje (Introduce
 * Parameter w IntelliJ sam przeniesie tu tworzenie zależności).
 */
public final class Main {
    private Main() {
    }

    public static ConfirmReservation confirmReservation() {
        return new ConfirmReservation();
    }
}
