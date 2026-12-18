package pl.training.workshop.m9.s06_modularmonolith.start;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * „Baza danych” starego systemu: globalne, mutowalne mapy dostępne z każdej klasy. Każdy test musi je czyścić
 * metodą {@code clear}, bo stan przeżywa między egzemplarzami {@code CinemaManager}.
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
