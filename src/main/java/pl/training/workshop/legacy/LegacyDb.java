package pl.training.workshop.legacy;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * "Baza danych" starego systemu - globalne, mutowalne mapy.
 *
 * <p>Każdy kod w procesie może czytać i zmieniać te mapy, więc nie wiadomo, kto jest właścicielem danych.
 * Testy muszą czyścić je przed i po scenariuszu ({@link #clear()}), a dwa testy uruchomione równolegle
 * popsują sobie stan. Patrz m9/s02 (jeden właściciel tabeli) i m7/s13 krok 3 (repozytorium rezerwacji).
 */
public final class LegacyDb {
    /**
     * Seanse. Rekord {@code Object[]}: [0] tytuł (String), [1] format (int: 1 = 2D, 2 = 3D, 3 = IMAX),
     * [2] początek (LocalDateTime), [3] liczba rzędów, [4] miejsc w rzędzie, [5] rząd, od którego
     * zaczyna się VIP, [6] zajęte miejsca (Set&lt;String&gt;, np. "A5" = litera miejsca i numer rzędu).
     */
    public static final Map<String, Object[]> SCREENINGS = new LinkedHashMap<>();
    /**
     * Rezerwacje. Rekord {@code Object[]}: [0] id seansu, [1] e-mail, [2] telefon (może być null),
     * [3] miejsca (String[]), [4] typy biletów (String[]), [5] rezerwacja przez internet (boolean),
     * [6] do zapłaty z opłatą rezerwacyjną (Double), [7] status (int: 0 = NEW, 1 = PAID, 2 = USED,
     * 3 = EXPIRED, 4 = CANCELLED), [8] chwila utworzenia (LocalDateTime), [9] karta (null do opłacenia),
     * [10] wartość samych biletów bez opłaty (Double; z niej liczą się punkty, zwroty i raporty).
     * Kolejność zachowana (LinkedHashMap), bo od niej zależy kolejność maili w expireOld.
     */
    public static final Map<String, Object[]> BOOKINGS = new LinkedHashMap<>();
    /** Punkty lojalnościowe według adresu e-mail. */
    public static final Map<String, Integer> LOYALTY = new HashMap<>();
    public static int sequence = 1; // licznik numerów rezerwacji B1, B2, ...; publiczny i zmienialny z zewnątrz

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
