package pl.training.workshop.m6.s03_typecode.start;

import pl.training.workshop.shared.Money;

/**
 * Start: odczyt wiersza repertuaru z CSV, w którym format seansu to surowy {@code int} (1=2D, 2=3D, 3=IMAX).
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>Kod typu: {@code formatCode} to zwykła liczba. Kompilator przepuści każdy {@code int},
 *       także 7 albo liczbę miejsc pomyloną z formatem.</li>
 *   <li>Wiedza o formacie jest rozrzucona: etykieta, cena i okulary to trzy osobne metody,
 *       każda z własnym {@code switch} albo porównaniem i własną gałęzią {@code default}.</li>
 *   <li>{@code needsGlasses} w ogóle nie waliduje kodu - dla 7 odpowie "nie". Dziś ratuje ją tylko to,
 *       że {@code label} jest wołane wcześniej i rzuca wyjątek.</li>
 * </ul>
 *
 * <p>Na co patrzeć: plik CSV musi dalej zawierać tę samą liczbę ({@code Diuna;3}). To granica trwałości -
 * dane zapisane wczoraj muszą wczytać się jutro. Komunikat "unknown format code" też jest częścią zachowania.
 */
public final class ScreeningCsv {
    public static final int FORMAT_2D = 1;
    public static final int FORMAT_3D = 2;
    public static final int FORMAT_IMAX = 3;

    /** Wiersz "tytuł;kod" - np. "Diuna;3". */
    public String describe(String line) {
        String[] parts = line.split(";");
        String title = parts[0];
        int formatCode = Integer.parseInt(parts[1].trim());
        return title + "|" + label(formatCode) + "|" + basePrice(formatCode)
                + "|okulary:" + (needsGlasses(formatCode) ? "tak" : "nie")
                + "|csv=" + toCsv(title, formatCode);
    }

    private String label(int formatCode) {
        return switch (formatCode) {
            case FORMAT_2D -> "2D";
            case FORMAT_3D -> "3D";
            case FORMAT_IMAX -> "IMAX";
            default -> throw new IllegalArgumentException("unknown format code: " + formatCode);
        };
    }

    private Money basePrice(int formatCode) {
        return switch (formatCode) {
            case FORMAT_2D -> Money.of("25.00");
            case FORMAT_3D -> Money.of("32.00");
            case FORMAT_IMAX -> Money.of("40.00");
            default -> throw new IllegalArgumentException("unknown format code: " + formatCode);
        };
    }

    private boolean needsGlasses(int formatCode) {
        return formatCode == FORMAT_3D; // brak walidacji: każdy inny int, także 7, znaczy "bez okularów"
    }

    private String toCsv(String title, int formatCode) {
        return title + ";" + formatCode;
    }
}
