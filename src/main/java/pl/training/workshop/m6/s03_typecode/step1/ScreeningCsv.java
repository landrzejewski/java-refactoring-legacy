package pl.training.workshop.m6.s03_typecode.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: Replace Type Code with Class - liczba zamienia się na {@link Format} raz, zaraz po odczycie CSV.
 *
 * <p>Co się zmieniło: metody prywatne przyjmują {@code Format} zamiast {@code int} (Change Signature),
 * ich {@code switch} działają na stałych enuma i nie potrzebują {@code default} - kompletność sprawdza kompilator.
 * Stałe {@code FORMAT_2D}, {@code FORMAT_3D}, {@code FORMAT_IMAX} zniknęły.
 *
 * <p>Co bez zmian: wynik, komunikat dla nieznanego kodu i zapis CSV ({@code format.code()} daje tę samą liczbę).
 * Zostaje na następny krok: trzy metody nadal pytają, jaki to format, zamiast zapytać sam format.
 */
public final class ScreeningCsv {
    /** Wiersz "tytuł;kod" - np. "Diuna;3". */
    public String describe(String line) {
        String[] parts = line.split(";");
        String title = parts[0];
        Format format = Format.fromCode(Integer.parseInt(parts[1].trim())); // granica: int -> typ, tylko tutaj
        return title + "|" + label(format) + "|" + basePrice(format)
                + "|okulary:" + (needsGlasses(format) ? "tak" : "nie")
                + "|csv=" + toCsv(title, format);
    }

    private String label(Format format) {
        return switch (format) {
            case TWO_D -> "2D";
            case THREE_D -> "3D";
            case IMAX -> "IMAX";
        };
    }

    private Money basePrice(Format format) {
        return switch (format) {
            case TWO_D -> Money.of("25.00");
            case THREE_D -> Money.of("32.00");
            case IMAX -> Money.of("40.00");
        };
    }

    private boolean needsGlasses(Format format) {
        return format == Format.THREE_D;
    }

    private String toCsv(String title, Format format) {
        return title + ";" + format.code();
    }
}
