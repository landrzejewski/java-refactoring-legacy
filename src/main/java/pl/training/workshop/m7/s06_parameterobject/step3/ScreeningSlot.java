package pl.training.workshop.m7.s06_parameterobject.step3;

import java.time.LocalDate;
import java.util.Set;

/**
 * Krok 3: walidacja w konstruktorze rekordu - niepoprawny termin w ogóle nie powstaje.
 *
 * To ZMIANA KONTRAKTU, nie refaktoryzacja: komunikaty są te same, ale wyjątek pojawia się
 * wcześniej (przy tworzeniu obiektu) i także dla describe(), które dotąd niczego nie sprawdzało.
 * Klient, który logował opis przed wyceną, przestanie dostawać log. Dlatego osobny krok
 * i osobny commit, a test opisuje nowy moment błędu.
 *
 * Uwaga: rekord jest niezmienny i poprawny z definicji, więc metody przyjmujące ScreeningSlot
 * nie muszą go sprawdzać ("parse, don't validate").
 */
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
    private static final Set<String> FORMATS = Set.of("2D", "3D", "IMAX");

    public ScreeningSlot {
        if (hall < 1 || hall > 8) {
            throw new IllegalArgumentException("nie ma sali " + hall + " (" + screeningId + ")");
        }
        if (!FORMATS.contains(format)) { // Set.of(...).contains(null) rzuca NPE, jak switch(null) w start
            throw new IllegalArgumentException("nieznany format " + format + " (" + screeningId + ")");
        }
    }

    public String label() {
        return screeningId + " " + date + " sala " + hall + " (" + format + ")";
    }
}
