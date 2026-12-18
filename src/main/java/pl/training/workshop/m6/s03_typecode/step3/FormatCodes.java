package pl.training.workshop.m6.s03_typecode.step3;

import java.util.EnumMap;
import java.util.Map;

/**
 * Krok 3: mapper na granicy trwałości, tłumaczy kod {@code int} z CSV na {@link Format} i z powrotem.
 *
 * <p>Baza i CSV zostają przy liczbach 1, 2, 3. Gdy kiedyś przejdziemy na kody tekstowe ("IMAX"), zmieni się
 * tylko ta klasa - przez okres przejściowy może czytać oba zapisy. Sama zmiana zapisu to osobna decyzja,
 * nie część tej refaktoryzacji.
 *
 * <p>Pułapka: mapa nie jest sprawdzana przez kompilator. Format bez wpisu da {@code NullPointerException}
 * w {@code toCode} (rozpakowanie {@code null} do {@code int}). Ten krok ma sens, gdy zapis trwały naprawdę
 * może się zmienić; przy jednym stabilnym formacie danych pole {@code code} w enumie z kroku 2 jest prostsze.
 */
public final class FormatCodes {
    private static final Map<Format, Integer> CODES = new EnumMap<>(Map.of(
            Format.TWO_D, 1,
            Format.THREE_D, 2,
            Format.IMAX, 3));

    private FormatCodes() {
    }

    public static Format fromCode(int code) {
        for (Map.Entry<Format, Integer> entry : CODES.entrySet()) {
            if (entry.getValue() == code) {
                return entry.getKey();
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }

    public static int toCode(Format format) {
        return CODES.get(format); // brak wpisu -> null -> NullPointerException przy rozpakowaniu
    }
}
