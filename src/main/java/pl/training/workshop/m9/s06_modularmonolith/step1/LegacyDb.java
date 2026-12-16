package pl.training.workshop.m9.s06_modularmonolith.step1;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_modularmonolith.step1.notifications.LegacyMailer;
import pl.training.workshop.m9.s06_modularmonolith.step1.payments.LegacyPaymentGateway;
import pl.training.workshop.m9.s06_modularmonolith.step1.sales.Booking;

/** "Baza danych" starego systemu: globalne, mutowalne mapy dostępne z każdej klasy. */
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
