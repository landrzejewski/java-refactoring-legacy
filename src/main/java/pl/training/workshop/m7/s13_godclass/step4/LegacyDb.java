package pl.training.workshop.m7.s13_godclass.step4;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * "Baza danych" starego systemu - globalne, mutowalne mapy.
 *
 * Od kroku 3 rezerwacje są typem Booking zamiast Object[] (seanse nadal są tablicami).
 * Magazyn pozostaje globalny: zmiana współdzielenia i czasu życia stanu to osobna decyzja.
 */
public final class LegacyDb {
    public static final Map<String, Object[]> SCREENINGS = new LinkedHashMap<>();
    public static final Map<String, Booking> BOOKINGS = new LinkedHashMap<>();
    public static final Map<String, Integer> LOYALTY = new HashMap<>();
    public static int sequence = 1;

    private LegacyDb() {
    }

    public static void clear() {
        SCREENINGS.clear();
        BOOKINGS.clear();
        LOYALTY.clear();
        sequence = 1;
        LegacyMailer.SENT.clear();
        LegacyPaymentGateway.CHARGES.clear();
    }
}
